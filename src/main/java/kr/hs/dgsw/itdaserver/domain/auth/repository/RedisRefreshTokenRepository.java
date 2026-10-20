package kr.hs.dgsw.itdaserver.domain.auth.repository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;

@Repository
public class RedisRefreshTokenRepository {

    private final StringRedisTemplate redisTemplate;

    public RedisRefreshTokenRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String key(String jti, Long userId) {
        return "refresh:" + userId + ":" + jti;
    }

    public void save(String jti, Long userId, Instant expiresAt) {
        Instant now = Instant.now();
        Duration duration = Duration.between(now, expiresAt);

        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException();
        }
        redisTemplate.opsForValue().set(key(jti, userId), "1", duration);
    }

    public boolean consume(String jti, Long userId) {
        String key = key(jti, userId);
        Boolean deleted = redisTemplate.delete(key);
        return Boolean.TRUE.equals(deleted);
    }

    public void revoke(String jti, Long userId) {
        String key = key(jti, userId);
        redisTemplate.delete(key);
    }
}
