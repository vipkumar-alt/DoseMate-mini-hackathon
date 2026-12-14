package com.dosemate.auth;

import com.dosemate.common.exception.AppException;
import com.dosemate.common.exception.ErrorCode;
import com.dosemate.user.UserEntity;
import com.dosemate.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.mail.from-address}")
    private String fromAddress;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        String timezone = (request.getTimezone() != null && !request.getTimezone().isBlank())
            ? request.getTimezone() : "UTC";

        UserEntity user = UserEntity.builder()
            .email(email)
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .displayName(request.getDisplayName() != null ? request.getDisplayName() : email.split("@")[0])
            .timezone(timezone)
            .build();

        userRepository.save(user);
        log.info("New user registered: {}", user.getId());

        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        UserEntity user = userRepository.findByEmailAndDeletedAtIsNull(email)
            .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        if (user.getPasswordHash() == null ||
                !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
        String userId = jwtService.extractUserId(refreshToken);
        UserEntity user = userRepository.findActiveById(userId)
            .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return buildAuthResponse(user);
    }

    @Transactional
    public void forgotPassword(String email) {
        // Always return 200 to prevent enumeration
        userRepository.findByEmailAndDeletedAtIsNull(email.toLowerCase().trim())
            .ifPresent(user -> {
                String rawToken = generateSecureToken();
                String tokenHash = sha256(rawToken);

                PasswordResetTokenEntity token = PasswordResetTokenEntity.builder()
                    .userId(user.getId())
                    .tokenHash(tokenHash)
                    .expiresAt(Instant.now().plusSeconds(3600)) // 1 hour
                    .build();
                passwordResetTokenRepository.save(token);

                sendPasswordResetEmail(user.getEmail(), rawToken);
            });
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        String tokenHash = sha256(rawToken);
        PasswordResetTokenEntity token = passwordResetTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));

        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new AppException(ErrorCode.TOKEN_EXPIRED);
        }

        UserEntity user = userRepository.findActiveById(token.getUserId())
            .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        token.setUsedAt(Instant.now());
        passwordResetTokenRepository.save(token);
        log.info("Password reset for user {}", user.getId());
    }

    // ── helpers ────────────────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(UserEntity user) {
        String accessToken  = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());
        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(expirationMs / 1000)
            .userId(user.getId())
            .email(user.getEmail())
            .displayName(user.getDisplayName())
            .timezone(user.getTimezone())
            .build();
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 unavailable", e);
        }
    }

    private void sendPasswordResetEmail(String to, String rawToken) {
        try {
            String resetLink = frontendUrl + "/reset-password?token=" + rawToken;
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setFrom(fromAddress);
            message.setSubject("DoseMate — Password Reset");
            message.setText(
                "You requested a password reset for your DoseMate account.\n\n" +
                "Click the link below to set a new password (valid for 1 hour):\n" +
                resetLink + "\n\n" +
                "If you did not request this, you can safely ignore this email.\n\n" +
                "DoseMate does not provide medical advice. Always follow your healthcare professional's instructions."
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send password reset email to {}: {}", to, e.getMessage());
        }
    }
}
