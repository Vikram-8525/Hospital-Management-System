
package com.hms.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(
            String recipientEmail,
            String token) {

        String encodedEmail = URLEncoder.encode(
                recipientEmail,
                StandardCharsets.UTF_8
        );

        String encodedToken = URLEncoder.encode(
                token,
                StandardCharsets.UTF_8
        );

        String resetLink = frontendUrl
                + "/reset-password?email="
                + encodedEmail
                + "&token="
                + encodedToken;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);
        message.setSubject("Hospital Management System - Password Reset");

        message.setText(
                "Hello,\n\n"
                + "We received a request to reset your Hospital "
                + "Management System account password.\n\n"
                + "Click the link below to create a new password:\n\n"
                + resetLink
                + "\n\n"
                + "This link is valid for 15 minutes.\n\n"
                + "If you did not request this password reset, "
                + "please ignore this email.\n\n"
                + "Regards,\n"
                + "Hospital Management System"
        );

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new IllegalStateException(
                    "Unable to send password reset email.",
                    exception
            );
        }
    }
}
