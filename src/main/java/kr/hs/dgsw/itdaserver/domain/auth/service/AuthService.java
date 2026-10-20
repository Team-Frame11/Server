package kr.hs.dgsw.itdaserver.domain.auth.service;

import org.springframework.transaction.annotation.Transactional;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.SignupRequest;
import kr.hs.dgsw.itdaserver.domain.auth.entity.RefreshToken;
import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateEmailException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateUsernameException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidCredentialsException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.domain.auth.repository.RefreshTokenRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtProvider jwtProvider;

    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtProvider jwtProvider, RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String signup(SignupRequest request) {
        if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException();
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateUsernameException();
        }
        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(request.email(), passwordHash, request.username(), request.name(), request.birth(), request.gender());
        userRepository.save(user);
        return "회원가입이 완료 되었습니다.";
    }

    public IssuedTokens login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException());
        boolean passwordMatches = passwordEncoder.matches(request.password(), user.getPasswordHash());
        if (!passwordMatches) {
            throw new InvalidCredentialsException();

        }
        String jti = UUID.randomUUID().toString();
        String accessToken = jwtProvider.createAccessToken(user.getId());
        String refreshToken = jwtProvider.createRefreshToken(user.getId(), jti);
        RefreshToken refreshTokenEntity = new RefreshToken(jti, user.getId(), jwtProvider.getExpiration(refreshToken));
        refreshTokenRepository.save(refreshTokenEntity);
        return new IssuedTokens(accessToken, refreshToken);
    }
    @Transactional
    public IssuedTokens refresh(String refreshToken) {
        jwtProvider.validateRefreshToken(refreshToken);
        Long userId = jwtProvider.getUserId(refreshToken);
        String jti = jwtProvider.getTokenId(refreshToken);

        if (jti == null || jti.isBlank()) {
            throw new InvalidTokenException();
        }

        if (!userRepository.existsById(userId)) {
            throw new InvalidTokenException();
        }

        int deleteCount = refreshTokenRepository.consumeToken(jti, userId, Instant.now());

        if (deleteCount != 1) {
            throw new InvalidTokenException();
        }

        String newJti = UUID.randomUUID().toString();

        String newAccessToken = jwtProvider.createAccessToken(userId);
        String newRefreshToken = jwtProvider.createRefreshToken(userId, newJti);

        RefreshToken refreshTokenEntity = new RefreshToken(
                newJti, userId, jwtProvider.getExpiration(newRefreshToken)
        );
        refreshTokenRepository.save(refreshTokenEntity);

        return new IssuedTokens(newAccessToken, newRefreshToken);
    }

    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        final String jti;
        final Long userId;
        try {
            jwtProvider.validateRefreshToken(refreshToken);
            jti = jwtProvider.getTokenId(refreshToken);
            userId = jwtProvider.getUserId(refreshToken);
        } catch (InvalidTokenException exception) {
            // Invalid or expired cookies still need to be cleared by the controller.
            return;
        }
        if (jti != null && !jti.isBlank()) {
            refreshTokenRepository.revokeToken(jti, userId);
        }
    }
}
