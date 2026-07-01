package com.ideavault.backend.service.impl;

import com.ideavault.backend.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Override
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        if (fromEmail == null || fromEmail.trim().isEmpty()) {
            logger.warn("SMTP email username is not configured! Check spring.mail.username property.");
            throw new RuntimeException("Email service is currently unconfigured. Password reset email cannot be sent.");
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("IdeaVault - Password Reset Request");
            
            String content = "Hello,\n\n"
                    + "You requested to reset your password on IdeaVault.\n"
                    + "Please use the following verification code to reset your password:\n\n"
                    + "Code: " + resetToken + "\n\n"
                    + "This code is valid for 15 minutes. If you did not request a password reset, please ignore this email.\n\n"
                    + "Regards,\n"
                    + "The IdeaVault Team";
            
            message.setText(content);
            mailSender.send(message);
            logger.info("Password reset email successfully sent to {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Could not send password reset email. Please verify SMTP settings: " + e.getMessage(), e);
        }
    }
}
