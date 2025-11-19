package com.mycompany.chatrealtime.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    @Async
    public void sendVerificationEmail(String toEmail, String token) {
        try {
            String verificationUrl = baseUrl + "/api/auth/verify-email?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Email Verification - Chat Application");
            message.setText("Hello,\n\n" +
                    "Thank you for registering with our Chat Application.\n\n" +
                    "Please click the link below to verify your email address:\n" +
                    verificationUrl + "\n\n" +
                    "This link will expire in 24 hours.\n\n" +
                    "If you did not create an account, please ignore this email.\n\n" +
                    "Best regards,\n" +
                    "Chat Application Team");

            mailSender.send(message);
            log.info("Verification email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send verification email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send verification email");
        }
    }
    @Async
    public void sendPasswordResetEmail(String toEmail, String token) {
        try {
            String resetUrl = baseUrl + "/reset-password?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Password Reset Request - Chat Application");
            message.setText("Hello,\n\n" +
                    "You have requested to reset your password.\n\n" +
                    "Please click the link below to reset your password:\n" +
                    resetUrl + "\n\n" +
                    "This link will expire in 1 hour.\n\n" +
                    "If you did not request a password reset, please ignore this email.\n\n" +
                    "Best regards,\n" +
                    "Chat Application Team");

            mailSender.send(message);
            log.info("Password reset email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    @Async
    public void sendWorkspaceInvitationEmail(String toEmail, String inviterName, String workspaceName, String role, String invitationLink) {
        try {
            String subject = "📩 Lời mời tham gia Workspace: " + workspaceName;

            String text = String.format(
                    "Xin chào,\n\n" +
                            "%s đã mời bạn tham gia workspace \"%s\" với vai trò: %s.\n\n" +
                            "Vui lòng nhấn vào link sau để chấp nhận lời mời:\n%s\n\n" +
                            "⚠️ Lưu ý: Link này sẽ hết hạn sau 72 giờ.\n\n" +
                            "Trân trọng,\nChat Application Team",
                    inviterName, workspaceName, role, invitationLink
            );

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            log.info("✅ Workspace invitation email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("❌ Failed to send workspace invitation email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send workspace invitation email");
        }
    }
}
