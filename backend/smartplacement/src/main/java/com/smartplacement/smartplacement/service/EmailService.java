package com.smartplacement.smartplacement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Email dispatch service.
 * Logs links to the console for local visibility and sends real emails
 * asynchronously via NotificationService when SMTP is configured.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final NotificationService notificationService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public void sendPasswordResetEmail(String toEmail, String token) {
        String resetLink = frontendUrl + "/reset-password?token=" + token;
        log.info("=============================================================");
        log.info("[DEV EMAIL] Password Reset Requested");
        log.info("To:    {}", toEmail);
        log.info("Token: {}", token);
        log.info("Link:  {}", resetLink);
        log.info("=============================================================");

        notificationService.sendEmailAsync(
                toEmail,
                "Password Reset Request",
                "Click the link below to reset your SmartPlacement password (valid for 30 minutes):\n\n"
                        + resetLink
        );
    }

    public void sendVerificationEmail(String toEmail, String token) {
        String verifyLink = frontendUrl + "/verify-email?token=" + token;
        log.info("=============================================================");
        log.info("[DEV EMAIL] Email Verification Requested");
        log.info("To:    {}", toEmail);
        log.info("Token: {}", token);
        log.info("Link:  {}", verifyLink);
        log.info("=============================================================");

        notificationService.sendEmailAsync(
                toEmail,
                "Verify Your Email",
                "Welcome to SmartPlacement! Click the link below to verify your email:\n\n"
                        + verifyLink
        );
    }
}
