# Secure Web Authentication System

A learning project demonstrating two-factor authentication (2FA) for a web application. A user first registers and signs in with an email address and password, then verifies a one-time password (OTP) sent to their email address.

## Features

- User registration and login
- BCrypt password hashing (passwords are not stored in plain text)
- Six-digit email OTP generated with Java's `SecureRandom`
- OTP expiry (5 minutes) and a limited number of verification attempts
- A random bearer session token issued after successful OTP verification
- Simple HTML, CSS and JavaScript frontend
- Spring Boot REST API

## Technology

- Java 17+
- Spring Boot 3.4.2
- Maven
- Spring Mail
- Spring Security Crypto (BCrypt)
- HTML, CSS and JavaScript

## Important project status

This is an educational MVP. User records, OTP challenges and sessions are held in memory, so they are lost when the backend restarts. It is not production-ready. Before real deployment, add a database, persistent session management, rate limiting, HTTPS, CSRF protections appropriate to the chosen architecture, account recovery, monitoring and security review.

This project uses SMTP to deliver email OTPs. Firebase Admin SDK's `createCustomToken()` creates a Firebase custom sign-in token; it does not send an email OTP. Firebase Authentication can be integrated separately in a future version.

## Requirements

- JDK 17 or newer
- Maven 3.6+
- An SMTP account for sending OTP emails (for example, a Gmail account with a Google App Password)

Check installations:

```bash
java -version
mvn -version
```

## Configure email

For Gmail:
1. Enable 2-Step Verification on your Google account.
2. Create an App Password in your Google Account security settings (if eligible).
3. Do not use your normal Gmail password.
4. Set the following environment variables in the terminal before starting the backend:

**Windows PowerShell**
```powershell
$env:MAIL_HOST="smtp.gmail.com"
$env:MAIL_PORT="587"
$env:MAIL_USERNAME="your-email@gmail.com"
$env:MAIL_PASSWORD="your-16-character-app-password"
$env:MAIL_FROM="your-email@gmail.com"
```

**Git Bash**
```bash
export MAIL_HOST="smtp.gmail.com"
export MAIL_PORT="587"
export MAIL_USERNAME="your-email@gmail.com"
export MAIL_PASSWORD="your-16-character-app-password"
export MAIL_FROM="your-email@gmail.com"
```

Never put real credentials in source code or commit them to GitHub.

## Run the backend

From the `backend` folder (where `pom.xml` is located):

```bash
cd backend
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

## Run the frontend

Open `frontend/index.html` using VS Code Live Server, or serve the `frontend` folder on `http://localhost:5500`. The backend allows the common local development origins `http://localhost:5500` and `http://127.0.0.1:5500`.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create an account |
| POST | `/api/auth/login` | Check email/password and send OTP |
| POST | `/api/auth/verify-otp` | Verify OTP and issue session token |

Example request bodies:

Register:
```json
{"name":"Anshuman","email":"user@example.com","password":"A-strong-password-123"}
```

Login:
```json
{"email":"user@example.com","password":"A-strong-password-123"}
```

Verify:
```json
{"email":"user@example.com","otp":"123456"}
```

The verification response contains a demo bearer token. The current MVP does not yet protect additional application endpoints with that token.

## Project structure

```text
secure-web-auth/
├── backend/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/anshuman/securewebauth/
│           │   ├── SecureWebAuthApplication.java
│           │   ├── config/
│           │   │   └── WebConfig.java
│           │   ├── controller/
│           │   │   └── AuthController.java
│           │   ├── dto/
│           │   │   ├── RegisterRequest.java
│           │   │   ├── LoginRequest.java
│           │   │   ├── VerifyOtpRequest.java
│           │   │   └── ApiResponse.java
│           │   └── service/
│           │       ├── AuthService.java
│           │       └── EmailService.java
│           └── resources/
│               └── application.properties
├── frontend/
│   ├── index.html
│   ├── style.css
│   └── script.js
├── .env.example
├── .gitignore
└── README.md
```

## Future improvements

- Store users and OTP challenges in a database.
- Store OTP challenges securely with a keyed hash and add resend throttling.
- Add persistent, revocable sessions and token expiry.
- Add automated tests and deployment configuration.
- Evaluate AES encryption only for data that genuinely needs encryption at rest; do not use it as a substitute for password hashing or TLS.
- Optionally integrate Firebase Authentication after the basic flow is understood.
