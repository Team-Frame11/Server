package kr.hs.dgsw.itdaserver.domain.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.SignupRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MeResponse;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MessageResponse;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.TokenResponse;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.UsernameAvailabilityResponse;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.domain.auth.port.AuthService;
import kr.hs.dgsw.itdaserver.domain.auth.service.IssuedTokens;
import kr.hs.dgsw.itdaserver.global.security.jwt.JwtProperties;
import kr.hs.dgsw.itdaserver.global.security.jwt.RefreshCookieProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@Tag(name = "01. 인증 API", description = "회원가입, 로그인 및 JWT 토큰 관리 API")
@RestController
public class AuthController {
    private static final String REFRESH_TOKEN_COOKIE = "refreshToken";

    private final AuthService authService;
    private final JwtProperties jwtProperties;
    private final RefreshCookieProperties refreshCookieProperties;

    AuthController(
            AuthService authService,
            JwtProperties jwtProperties,
            RefreshCookieProperties refreshCookieProperties
    ) {
        this.authService = authService;
        this.jwtProperties = jwtProperties;
        this.refreshCookieProperties = refreshCookieProperties;
    }

    @Operation(summary = "회원가입")
    @PostMapping("/auth/signup")
    public MessageResponse signup(
            @RequestBody
            @Valid
            SignupRequest request
    ) {
        return new MessageResponse(authService.signup(request));
    }

    @Operation(summary = "로그인")
    @PostMapping("/auth/login")
    public ResponseEntity<TokenResponse> login(
            @RequestBody
            @Valid
            LoginRequest request
    ) {
        return toTokenResponse(authService.login(request), "로그인 완료");
    }

    @Operation(summary = "토큰 재발급")
    @PostMapping("/auth/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @CookieValue(value = REFRESH_TOKEN_COOKIE, required = false)
            String refreshToken
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidTokenException();
        }
        return toTokenResponse(authService.refresh(refreshToken), "토큰 재발급 완료");
    }

    private ResponseEntity<TokenResponse> toTokenResponse(IssuedTokens tokens, String message) {
        ResponseCookie refreshCookie = ResponseCookie.from(
                        REFRESH_TOKEN_COOKIE,
                        tokens.refreshToken()
                )
                .httpOnly(true)
                .secure(refreshCookieProperties.secure())
                .sameSite(refreshCookieProperties.sameSite())
                .path("/auth")
                .maxAge(jwtProperties.refreshTokenExpiration())
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(new TokenResponse(tokens.accessToken(), message));
    }

    @Operation(summary = "내 정보 조회")
    @GetMapping("/auth/me")
    public MeResponse me(
            @AuthenticationPrincipal
            Long userId
    ) {
        return authService.me(userId);
    }

    @Operation(summary = "아이디 중복 확인")
    @GetMapping("/auth/check-username")
    public UsernameAvailabilityResponse checkUsername(
            @RequestParam
            @NotBlank @Size(max = 255)
            String username
    ) {
        boolean available = authService.isUsernameAvailable(username);
        String message;
        if (available) {
            message = "사용 가능한 아이디입니다.";
        } else {
            message = "이미 사용 중인 아이디입니다.";
        }
        return new UsernameAvailabilityResponse(available, message);
    }

    @Operation(summary = "로그아웃")
    @PostMapping("/auth/logout")
    public ResponseEntity<MessageResponse> logout(
            @CookieValue(value = REFRESH_TOKEN_COOKIE, required = false) String refreshToken
    ) {
        authService.logout(refreshToken);
        ResponseCookie refreshCookie = ResponseCookie.from(
                        REFRESH_TOKEN_COOKIE,
                        ""
                )
                .httpOnly(true)
                .secure(refreshCookieProperties.secure())
                .sameSite(refreshCookieProperties.sameSite())
                .path("/auth")
                .maxAge(0)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(new MessageResponse("로그아웃이 완료되었습니다."));
    }
}