package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.AuthResponse;
import com.smartplacement.smartplacement.dto.ForgotPasswordRequest;
import com.smartplacement.smartplacement.dto.LoginRequest;
import com.smartplacement.smartplacement.dto.RegisterRequest;
import com.smartplacement.smartplacement.dto.ResendVerificationRequest;
import com.smartplacement.smartplacement.dto.ResetPasswordRequest;
import com.smartplacement.smartplacement.entity.EmailVerificationToken;
import com.smartplacement.smartplacement.entity.PasswordResetToken;
import com.smartplacement.smartplacement.entity.RefreshToken;
import com.smartplacement.smartplacement.entity.User;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.exception.ResourceNotFoundException;
import com.smartplacement.smartplacement.repository.EmailVerificationTokenRepository;
import com.smartplacement.smartplacement.repository.PasswordResetTokenRepository;
import com.smartplacement.smartplacement.repository.UserRepository;
import com.smartplacement.smartplacement.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int PASSWORD_RESET_EXPIRY_MINUTES = 30;
    private static final int EMAIL_VERIFICATION_EXPIRY_HOURS = 24;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final EmailService emailService;

    // 1. REGISTER NEW USER
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        // Guard: Check if email is already registered
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered: " + normalizedEmail);
        }

        // Security: Public registration only permits STUDENT or RECRUITER
        String requestedRole = (request.getRole() != null && !request.getRole().isBlank())
                ? request.getRole().trim().toUpperCase()
                : "STUDENT";

        if (!"STUDENT".equals(requestedRole) && !"RECRUITER".equals(requestedRole)) {
            throw new BadRequestException(
                    "Public registration only allows STUDENT or RECRUITER roles. Contact an administrator for elevated access."
            );
        }
        String roleStr = requestedRole;

        // Create new User entity with encrypted password
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword())) // BCrypt hash
                .phone(request.getPhone())
                .role(roleStr)
                .emailVerified(false)
                .accountStatus("ACTIVE")
                .build();

        User savedUser = userRepository.save(user);

        // FR-07: Create and send email verification token
        createAndSendVerificationToken(savedUser);

        // Generate JWT Token
        String roleName = savedUser.getRole() != null ? savedUser.getRole() : "STUDENT";
        String token = jwtService.generateToken(savedUser.getEmail(), roleName);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .role(roleName)
                .emailVerified(Boolean.TRUE.equals(savedUser.getEmailVerified()))
                .accountStatus(savedUser.getAccountStatus())
                .build();
    }

    // 2. LOGIN USER
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        try {
            // Authenticate credentials via Spring Security's AuthenticationManager
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
            );
        } catch (LockedException ex) {
            throw new BadRequestException("Your account is suspended. Please contact an administrator.");
        } catch (DisabledException ex) {
            throw new BadRequestException("Your account has been deactivated. Please contact an administrator.");
        }

        // Fetch user from DB
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", normalizedEmail));

        // Generate JWT Token
        String roleName = user.getRole() != null ? user.getRole() : "STUDENT";
        String token = jwtService.generateToken(user.getEmail(), roleName);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(roleName)
                .emailVerified(Boolean.TRUE.equals(user.getEmailVerified()))
                .accountStatus(user.getAccountStatus() != null ? user.getAccountStatus() : "ACTIVE")
                .build();
    }

    // 3. LOGOUT USER
    @Transactional
    public void logout(Long userId) {
        refreshTokenService.deleteByUserId(userId);
    }

    // 4. FORGOT PASSWORD (FR-05)
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            passwordResetTokenRepository.deleteByUser(user);

            String tokenValue = UUID.randomUUID().toString();
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .token(tokenValue)
                    .user(user)
                    .expiryDate(LocalDateTime.now().plusMinutes(PASSWORD_RESET_EXPIRY_MINUTES))
                    .used(false)
                    .build();

            passwordResetTokenRepository.save(resetToken);
            emailService.sendPasswordResetEmail(user.getEmail(), tokenValue);
        });
    }

    // 5. RESET PASSWORD (FR-06)
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken().trim())
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));

        if (resetToken.isUsed()) {
            throw new BadRequestException("This password reset token has already been used.");
        }
        if (resetToken.isExpired()) {
            throw new BadRequestException("This password reset token has expired. Please request a new one.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        // Invalidate existing refresh tokens so old sessions must log in with new password
        refreshTokenService.deleteByUserId(user.getId());
    }

    // 6. VERIFY EMAIL (FR-07)
    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken verificationToken = emailVerificationTokenRepository.findByToken(token.trim())
                .orElseThrow(() -> new BadRequestException("Invalid email verification token."));

        if (verificationToken.isUsed()) {
            throw new BadRequestException("This email verification token has already been used.");
        }
        if (verificationToken.isExpired()) {
            throw new BadRequestException("This email verification token has expired. Please request a new one.");
        }

        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        verificationToken.setUsed(true);
        emailVerificationTokenRepository.save(verificationToken);
    }

    // 7. RESEND VERIFICATION EMAIL (FR-07)
    @Transactional
    public void resendVerificationEmail(ResendVerificationRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", normalizedEmail));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BadRequestException("Email is already verified.");
        }

        createAndSendVerificationToken(user);
    }

    private void createAndSendVerificationToken(User user) {
        emailVerificationTokenRepository.deleteByUser(user);

        String tokenValue = UUID.randomUUID().toString();
        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .token(tokenValue)
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(EMAIL_VERIFICATION_EXPIRY_HOURS))
                .used(false)
                .build();

        emailVerificationTokenRepository.save(verificationToken);
        emailService.sendVerificationEmail(user.getEmail(), tokenValue);
    }
}
