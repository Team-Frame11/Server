package kr.hs.dgsw.itdaserver.domain.auth.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import kr.hs.dgsw.itdaserver.domain.auth.entity.EmailVerification;
import kr.hs.dgsw.itdaserver.domain.auth.repository.EmailVerificationRepository;
import kr.hs.dgsw.itdaserver.domain.auth.repository.PasswordResetRateLimiter;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.mail.GmailApiMailSender;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailVerificationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DefaultRedisScript<Long> COUNT = new DefaultRedisScript<>("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then redis.call('EXPIRE', KEYS[1], 3600) end
            return count
            """, Long.class);
    private final EmailVerificationRepository verifications;
    private final UserRepository users;
    private final GmailApiMailSender mail;
    private final StringRedisTemplate redis;

    public EmailVerificationService(EmailVerificationRepository verifications, UserRepository users,
                                    GmailApiMailSender mail, StringRedisTemplate redis) {
        this.verifications = verifications;
        this.users = users;
        this.mail = mail;
        this.redis = redis;
    }

    public boolean allowAttempt(String ip) {
        return withinLimit("attempt", ip, 30);
    }

    private boolean withinLimit(String purpose, String ip, long limit) {
        Long count = redis.execute(COUNT, List.of("email-verification:" + purpose + ":" + hash(ip)));
        return count != null && count <= limit;
    }

    @Transactional
    public boolean request(String email, String ip) {
        if (!mail.isConfigured()) return false;
        if (!withinLimit("request", ip, 10)) return true;
        if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(
                "email-verification:cooldown:" + hash(email), "1", Duration.ofSeconds(60)))) return true;
        if (users.existsByEmail(email)) return true;
        String code = random(6);
        EmailVerification verification = verifications.findForUpdate(email).orElse(null);
        if (verification == null) {
            verification = new EmailVerification(email, hash(code), Instant.now().plusSeconds(600));
        } else {
            verification.issue(hash(code), Instant.now().plusSeconds(600));
        }
        verification = verifications.saveAndFlush(verification);
        if (!mail.sendEmailVerification(email, code)) {
            // 외부 발송 실패 시 발급한 코드를 사용할 수 없도록 한다.
            verification.issue(hash(random(32)), Instant.now());
        }
        return true;
    }

    // 잘못된 코드의 시도 횟수도 커밋해야 하므로 실패를 예외로 던지지 않는다.
    @Transactional
    public String confirm(String email, String code) {
        EmailVerification verification = verifications.findForUpdate(email).orElse(null);
        String proof = random(32);
        return verification != null && verification.confirm(hash(code), hash(proof), Instant.now()) ? proof : null;
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void consume(String email, String proof) {
        EmailVerification verification = verifications.findForUpdate(email).orElse(null);
        if (verification == null || !verification.consume(hash(proof), Instant.now())) {
            throw new IllegalArgumentException("이메일 인증이 필요하거나 인증 유효기간이 만료되었습니다.");
        }
    }

    private static String random(int bytes) {
        byte[] value = new byte[bytes];
        RANDOM.nextBytes(value);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private static String hash(String value) { return PasswordResetRateLimiter.sha256(value); }
}
