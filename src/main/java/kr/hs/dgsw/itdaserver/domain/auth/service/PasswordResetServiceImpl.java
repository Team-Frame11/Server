package kr.hs.dgsw.itdaserver.domain.auth.service;

import kr.hs.dgsw.itdaserver.domain.auth.dto.request.PasswordResetRequest;
import kr.hs.dgsw.itdaserver.domain.auth.entity.PasswordResetToken;
import kr.hs.dgsw.itdaserver.domain.auth.exception.PasswordResetUnavailableException;
import kr.hs.dgsw.itdaserver.domain.auth.port.PasswordResetService;
import kr.hs.dgsw.itdaserver.domain.auth.repository.PasswordResetRateLimiter;
import kr.hs.dgsw.itdaserver.domain.auth.repository.PasswordResetTokenRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.mail.GmailApiMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);

    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordResetRateLimiter rateLimiter;
    private final GmailApiMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetServiceImpl(UserRepository users, PasswordResetTokenRepository tokens,
                                   PasswordResetRateLimiter rateLimiter, GmailApiMailSender mailSender,
                                   PasswordEncoder passwordEncoder) {
        this.users = users;
        this.tokens = tokens;
        this.rateLimiter = rateLimiter;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void requestReset(String email, String clientAddress) {
        if (!mailSender.isConfigured()) {
            throw new PasswordResetUnavailableException();
        }
        String emailHash = PasswordResetRateLimiter.sha256(email.toLowerCase(Locale.ROOT));
        if (!rateLimiter.allow(emailHash, clientAddress)) {
            return;
        }
        // 회원가입 시 저장한 이메일 주소와 정확히 일치하는 사용자를 조회한다.
        User user = users.findByEmail(email).orElse(null);
        if (user == null) {
            return;
        }

        byte[] randomBytes = new byte[6];
        RANDOM.nextBytes(randomBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        PasswordResetToken resetToken = new PasswordResetToken(user.getId(),
                PasswordResetRateLimiter.sha256(token), Instant.now().plus(TOKEN_LIFETIME));
        tokens.saveAndFlush(resetToken);

        if (!mailSender.sendPasswordReset(user.getEmail(), token)) {
            resetToken = tokens.findById(user.getId()).orElseThrow();
            resetToken.consume();
            // 이메일 가입 여부가 드러나지 않도록 동일한 응답을 유지한다.
        }
    }

    @Override
    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        if (request.newPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
        }
        PasswordResetToken token = tokens.findByTokenHash(PasswordResetRateLimiter.sha256(request.token()))
                .filter(value -> value.isUsable(Instant.now()))
                .orElseThrow(() -> new IllegalArgumentException("재설정 토큰이 유효하지 않거나 만료되었습니다."));
        User user = users.findById(token.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("재설정 토큰이 유효하지 않거나 만료되었습니다."));
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        // 행 잠금과 트랜잭션으로 비밀번호 변경과 토큰 사용 처리를 함께 반영한다.
        token.consume();
    }
}
