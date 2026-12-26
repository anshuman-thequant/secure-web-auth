package com.anshuman.securewebauth.service;

import com.anshuman.securewebauth.dto.ApiResponse;
import com.anshuman.securewebauth.dto.LoginRequest;
import com.anshuman.securewebauth.dto.RegisterRequest;
import com.anshuman.securewebauth.dto.VerifyOtpRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private static final long OTP_LIFETIME_SECONDS = 300;
    private static final int MAX_OTP_ATTEMPTS = 5;

    private final Map<String, UserRecord> users = new ConcurrentHashMap<>();
    private final Map<String, OtpChallenge> challenges = new ConcurrentHashMap<>();
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(PasswordEncoder passwordEncoder, EmailService emailService) {
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public ApiResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        UserRecord newUser = new UserRecord(
                request.name().trim(),
                passwordEncoder.encode(request.password())
        );

        if (users.putIfAbsent(email, newUser) != null) {
            return ApiResponse.error("An account with this email already exists.");
        }
        return ApiResponse.ok("Account created. You can now log in.");
    }

    public ApiResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        UserRecord user = users.get(email);

        if (user == null || !passwordEncoder.matches(request.password(), user.passwordHash())) {
            return ApiResponse.error("Invalid email or password.");
        }

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        challenges.put(email, new OtpChallenge(hashOtp(otp),
                Instant.now().plusSeconds(OTP_LIFETIME_SECONDS), 0));

        try {
            emailService.sendOtp(email, otp);
        } catch (RuntimeException ex) {
            challenges.remove(email);
            return ApiResponse.error("Could not send the OTP email. Check the SMTP environment variables.");
        }

        return ApiResponse.ok("OTP sent to your email address. It expires in 5 minutes.");
    }

    public ApiResponse verifyOtp(VerifyOtpRequest request) {
        String email = normalizeEmail(request.email());
        OtpChallenge challenge = challenges.get(email);

        if (challenge == null) {
            return ApiResponse.error("No active OTP challenge. Please log in again.");
        }
        if (Instant.now().isAfter(challenge.expiresAt())) {
            challenges.remove(email);
            return ApiResponse.error("OTP expired. Please log in again.");
        }
        if (challenge.attempts() >= MAX_OTP_ATTEMPTS) {
            challenges.remove(email);
            return ApiResponse.error("Too many incorrect attempts. Please log in again.");
        }

        String submittedHash = hashOtp(request.otp());
        if (!MessageDigest.isEqual(
                submittedHash.getBytes(StandardCharsets.UTF_8),
                challenge.otpHash().getBytes(StandardCharsets.UTF_8))) {
            challenges.put(email, new OtpChallenge(
                    challenge.otpHash(), challenge.expiresAt(), challenge.attempts() + 1));
            return ApiResponse.error("Incorrect OTP.");
        }

        challenges.remove(email);
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        String sessionToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        sessions.put(sessionToken, email);

        return ApiResponse.authenticated("Two-factor authentication successful.", sessionToken);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String hashOtp(String otp) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(otp.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash OTP.", ex);
        }
    }

    private record UserRecord(String name, String passwordHash) {}
    private record OtpChallenge(String otpHash, Instant expiresAt, int attempts) {}
}
