package kr.hs.dgsw.itdaserver.domain.auth.repository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;

@Repository
public class PasswordResetRateLimiter {
    private static final DefaultRedisScript<Long> COUNT_REQUEST = new DefaultRedisScript<>("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then redis.call('EXPIRE', KEYS[1], 3600) end
            return count
            """, Long.class);

    private final StringRedisTemplate redis;

    public PasswordResetRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean allow(String emailHash, String clientAddress) {
        Long requests = redis.execute(COUNT_REQUEST,
                List.of("password-reset:ip:" + sha256(clientAddress)));
        if (requests == null || requests > 10) {
            return false;
        }
        return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(
                "password-reset:email:" + emailHash, "1", Duration.ofSeconds(60)));
    }

    public boolean allowResetAttempt(String clientAddress) {
        Long requests = redis.execute(COUNT_REQUEST,
                List.of("password-reset:attempt:" + sha256(clientAddress)));
        return requests != null && requests <= 30;
    }

    public static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", exception);
        }
    }
}
