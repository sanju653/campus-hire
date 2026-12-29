package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.entity.RefreshToken;
import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.security.JwtService;
import com.smartplacement.smartplacement.service.AuthService;
import com.smartplacement.smartplacement.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    // POST /api/v1/auth/register
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully. Please verify your email.", response));
    }

    // POST /api/v1/auth/login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    // POST /api/v1/auth/refresh-token
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken());
        refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();
        String roleName = user.getRole() != null ? user.getRole() : "STUDENT";
        String newAccessToken = jwtService.generateToken(user.getEmail(), roleName);

        AuthResponse response = AuthResponse.builder()
                .token(newAccessToken)
                .tokenType("Bearer")
                .refreshToken(refreshToken.getToken())
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(roleName)
                .emailVerified(Boolean.TRUE.equals(user.getEmailVerified()))
                .accountStatus(user.getAccountStatus() != null ? user.getAccountStatus() : "ACTIVE")
                .build();

        return ResponseEntity.ok(ApiResponse.success("Access token refreshed successfully", response));
    }

    // POST /api/v1/auth/logout/{userId}
    @PostMapping("/logout/{userId}")
    public ResponseEntity<ApiResponse<String>> logout(@PathVariable Long userId) {
        authService.logout(userId);
        return ResponseEntity.ok(ApiResponse.success("User logged out successfully. Refresh token invalidated.", null));
    }

    // POST /api/v1/auth/forgot-password (FR-05)
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.success(
                "If an account exists for that email, a password reset link has been sent.", null
        ));
    }

    // POST /api/v1/auth/reset-password (FR-06)
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(
                "Password has been reset successfully. You can now log in with your new password.", null
        ));
    }

    // GET /api/v1/auth/verify-email?token=... (FR-07)
    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse<String>> verifyEmail(@RequestParam("token") String token) {
        authService.verifyEmail(token);
        return ResponseEntity.ok(ApiResponse.success("Email verified successfully.", null));
    }

    // POST /api/v1/auth/resend-verification (FR-07)
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<String>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request
    ) {
        authService.resendVerificationEmail(request);
        return ResponseEntity.ok(ApiResponse.success("Verification email has been resent.", null));
    }
}
