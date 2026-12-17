package kr.hs.dgsw.itdaserver.domain.auth.service;

import kr.hs.dgsw.itdaserver.domain.auth.dto.request.ChangePasswordRequest;
import kr.hs.dgsw.itdaserver.domain.auth.port.AuthService;
import kr.hs.dgsw.itdaserver.domain.auth.repository.RedisRefreshTokenRepository;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MeResponse;
import org.springframework.transaction.annotation.Transactional;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.SignupRequest;
import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateEmailException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateUsernameException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidCredentialsException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {
    private static final String TEST_ACCOUNT_EMAIL_DOMAIN = "@example.com";

    private final EmailVerificationService emailVerificationService;
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtProvider jwtProvider;

    private final RedisRefreshTokenRepository refreshTokenRepository;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            RedisRefreshTokenRepository refreshTokenRepository,
            EmailVerificationService emailVerificationService
    ) {
        this.emailVerificationService = emailVerificationService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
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
        emailVerificationService.consume(request.email(), request.emailVerificationToken());
        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(request.email(), passwordHash, request.username(), request.name(), request.birth(), request.gender());
        userRepository.save(user);
        return "회원가입이 완료 되었습니다.";
    }

    @Override
    @Transactional
    public IssuedTokens login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException());
        boolean passwordMatches = passwordEncoder.matches(request.password(), user.getPasswordHash());
        if (!passwordMatches) {
            throw new InvalidCredentialsException();

        }
        if (user.getEmail().endsWith(TEST_ACCOUNT_EMAIL_DOMAIN)) {
            user.resetSurveyCheck();
        }
        String jti = UUID.randomUUID().toString();
        String accessToken = jwtProvider.createAccessToken(user.getId(), user.getRole());
        String refreshToken = jwtProvider.createRefreshToken(user.getId(), jti);
        refreshTokenRepository.save(
                jti,
                user.getId(),
                jwtProvider.getExpiration(refreshToken)
        );
        return new IssuedTokens(accessToken, refreshToken);
    }

    @Override
    @Transactional
    public IssuedTokens refresh(String refreshToken) {
        jwtProvider.validateRefreshToken(refreshToken);
        Long userId = jwtProvider.getUserId(refreshToken);
        String jti = jwtProvider.getTokenId(refreshToken);

        if (jti == null || jti.isBlank()) {
            throw new InvalidTokenException();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(InvalidTokenException::new);

        boolean consumed = refreshTokenRepository.consume(jti, userId);

        if (!consumed) {
            throw new InvalidTokenException();
        }

        String newJti = UUID.randomUUID().toString();

        String newAccessToken = jwtProvider.createAccessToken(userId, user.getRole());
        String newRefreshToken = jwtProvider.createRefreshToken(userId, newJti);

        refreshTokenRepository.save(
                newJti,
                userId,
                jwtProvider.getExpiration(newRefreshToken)
        );
        return new IssuedTokens(newAccessToken, newRefreshToken);
    }

    @Override
    @Transactional(readOnly = true)
    public MeResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(InvalidTokenException::new);
        return new MeResponse(user.getId(), user.getName(), user.getUsername(), user.getEmail(), user.getRole());
    }

    @Override
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    @Override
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
            refreshTokenRepository.revoke(jti, userId);
        }
    }

    @Override
    @Transactional
    public String changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(InvalidTokenException::new);

        if (!passwordEncoder.matches(
                request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }

        if (request.newPassword()
                .getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
        }

        String encodedPassword = passwordEncoder.encode(request.newPassword());
        user.changePassword(encodedPassword);

        return "비밀번호가 변경되었습니다.";
    }
}
