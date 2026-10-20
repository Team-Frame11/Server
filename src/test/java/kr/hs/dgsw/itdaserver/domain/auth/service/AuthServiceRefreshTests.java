package kr.hs.dgsw.itdaserver.domain.auth.service;

import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import org.springframework.data.redis.core.StringRedisTemplate;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:refresh_rotation;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
class AuthServiceRefreshTests {
    @Autowired
    private AuthService authService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StringRedisTemplate redis;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void refreshRejectsUsedTokenAndAllowsReplacementToken() {
        User user = userRepository.save(new User(
                "rotation@example.test", passwordEncoder.encode("test-password"),
                "rotation-user", "테스트", LocalDate.of(2000, 1, 1), "MALE"
        ));
        IssuedTokens initial = authService.login(new LoginRequest("rotation-user", "test-password"));
        String initialJti = jwtProvider.getTokenId(initial.refreshToken());
        assertTrue(Boolean.TRUE.equals(redis.hasKey("refresh:" + user.getId() + ":" + initialJti)));

        IssuedTokens replacement = authService.refresh(initial.refreshToken());
        String replacementJti = jwtProvider.getTokenId(replacement.refreshToken());
        assertNotEquals(initialJti, replacementJti);
        assertFalse(Boolean.TRUE.equals(redis.hasKey("refresh:" + user.getId() + ":" + initialJti)));
        String replacementKey = "refresh:" + user.getId() + ":" + replacementJti;
        assertEquals("1", redis.opsForValue().get(replacementKey));
        long ttl = redis.getExpire(replacementKey);
        assertTrue(ttl > 0 && ttl <= 604800);

        assertThrows(InvalidTokenException.class, () -> authService.refresh(initial.refreshToken()));

        IssuedTokens next = authService.refresh(replacement.refreshToken());
        assertFalse(Boolean.TRUE.equals(redis.hasKey("refresh:" + user.getId() + ":" + replacementJti)));
        assertTrue(Boolean.TRUE.equals(redis.hasKey("refresh:" + user.getId() + ":" + jwtProvider.getTokenId(next.refreshToken()))));
    }
}
