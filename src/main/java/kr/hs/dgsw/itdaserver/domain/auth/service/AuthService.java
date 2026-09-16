package kr.hs.dgsw.itdaserver.domain.auth.service;

import kr.hs.dgsw.itdaserver.domain.auth.dto.request.RefreshTokenRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.SignupRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.TokenResponse;
import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateEmailException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidCredentialsException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtProvider jwtProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException();
        }
        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(request.email(), passwordHash);
        userRepository.save(user);
        return "회원가입이 완료 되었습니다.";
    }

    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException());
        boolean passwordMatches = passwordEncoder.matches(request.password(), user.getPasswordHash());
        if (!passwordMatches) {
            throw new InvalidCredentialsException();

        }
        String accessToken = jwtProvider.createAccessToken(user.getId());
        String refreshToken = jwtProvider.createRefreshToken(user.getId());
        return new TokenResponse(accessToken, refreshToken);
    }

    public TokenResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        jwtProvider.validateRefreshToken(refreshToken);
        Long userId = jwtProvider.getUserId(refreshToken);

        if (!userRepository.existsById(userId)) {
            throw new InvalidTokenException();
        }
        String newAccessToken = jwtProvider.createAccessToken(userId);
        String newRefreshToken = jwtProvider.createRefreshToken(userId);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }
}
