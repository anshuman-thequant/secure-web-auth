package com.anshuman.securewebauth.dto;

public record ApiResponse(
        boolean success,
        String message,
        String sessionToken
) {
    public static ApiResponse ok(String message) {
        return new ApiResponse(true, message, null);
    }

    public static ApiResponse authenticated(String message, String token) {
        return new ApiResponse(true, message, token);
    }

    public static ApiResponse error(String message) {
        return new ApiResponse(false, message, null);
    }
}
