
package com.hms.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hms.entity.PasswordResetToken;
import com.hms.entity.User;
import com.hms.repository.PasswordResetTokenRepository;
import com.hms.repository.UserRepository;

@Service
public class ForgotPasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    public ForgotPasswordService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // ==========================================
    // GENERATE TOKEN AND SEND RESET EMAIL
    // ==========================================

    @Transactional
    public String forgotPassword(String loginEmail) {

        User user = userRepository
                .findByLoginEmail(loginEmail)
                .orElse(null);

        // Avoid revealing whether an account exists.
        if (user == null || !user.isEnabled()) {
            return "If an enabled account exists, a password reset email will be sent.";
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Remove any previous reset token.
        tokenRepository.deleteByUserId(user.getId());

        PasswordResetToken resetToken = new PasswordResetToken(
                token,
                user,
                LocalDateTime.now().plusMinutes(15)
        );

        tokenRepository.save(resetToken);

        // Send reset link through Gmail.
        emailService.sendPasswordResetEmail(
                user.getLoginEmail(),
                token
        );

        return "If an enabled account exists, a password reset email will be sent.";
    }

    // ==========================================
    // VALIDATE TOKEN AND RESET PASSWORD
    // ==========================================

    @Transactional
    public String resetPassword(
            String loginEmail,
            String token,
            String newPassword) {

        PasswordResetToken resetToken = tokenRepository
                .findByToken(token)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invalid or expired password reset link."
                        )
                );

        if (!resetToken.getUser().getLoginEmail()
                .equalsIgnoreCase(loginEmail)) {

            throw new RuntimeException(
                    "Invalid or expired password reset link."
            );
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            tokenRepository.deleteByToken(token);

            throw new RuntimeException(
                    "Invalid or expired password reset link."
            );
        }

        User user = resetToken.getUser();

        if (!user.isEnabled()) {
            throw new RuntimeException(
                    "This account is disabled."
            );
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        // Token can no longer be reused.
        tokenRepository.deleteByToken(token);

        return "Password reset successfully.";
    }
}
