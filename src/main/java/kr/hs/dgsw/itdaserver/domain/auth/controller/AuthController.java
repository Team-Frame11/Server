package kr.hs.dgsw.itdaserver.domain.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.ChangePasswordRequest;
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

    @Operation(summary = "회원가입", description = "이메일 코드 확인 API에서 받은 emailVerificationToken이 필요합니다. 인증한 이메일과 일치해야 하며 10분 동안 한 번만 사용할 수 있습니다.")
    @PostMapping("/api/auth/signup")
    public MessageResponse signup(
            @RequestBody
            @Valid
            SignupRequest request
    ) {
        return new MessageResponse(authService.signup(request));
    }

    @Operation(summary = "로그인")
    @PostMapping("/api/auth/login")
    public ResponseEntity<TokenResponse> login(
            @RequestBody
            @Valid
            LoginRequest request
    ) {
        return toTokenResponse(authService.login(request), "로그인 완료");
    }

    @Operation(summary = "토큰 재발급")
    @PostMapping("/api/auth/refresh")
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
                .path("/api/auth")
                .maxAge(jwtProperties.refreshTokenExpiration())
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(new TokenResponse(tokens.accessToken(), message));
    }

    @Operation(summary = "내 정보 조회")
    @GetMapping("/api/auth/me")
    public MeResponse me(
            @AuthenticationPrincipal
            Long userId
    ) {
        return authService.me(userId);
    }

    @Operation(summary = "비밀번호 변경", description = "로그인한 사용자의 현재 비밀번호를 확인한 후 새 비밀번호로 변경합니다. "
            + "새 비밀번호는 8~72자이며 UTF-8 기준 72바이트 이하여야 합니다. "
            + "비밀번호 재입력 값의 일치 검사는 프론트에서 처리합니다. 기존 발급 토큰은 이 API에서 폐기하지 않습니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "비밀번호 변경 완료",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                            examples = @ExampleObject(value = "{\"message\":\"비밀번호가 변경되었습니다.\"}"))),
            @ApiResponse(responseCode = "400", description = "현재 비밀번호 불일치 또는 요청 값 검증 실패",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                            examples = {
                                    @ExampleObject(name = "현재 비밀번호 불일치", value = "{\"message\":\"현재 비밀번호가 일치하지 않습니다.\"}"),
                                    @ExampleObject(name = "요청 값 검증 실패", value = "{\"message\":\"요청 값을 확인해 주세요.\"}"),
                                    @ExampleObject(name = "바이트 제한 초과", value = "{\"message\":\"비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.\"}")
                            })),
            @ApiResponse(responseCode = "401", description = "로그인 인증 정보가 없거나 유효하지 않음",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class)))
    })
    @PatchMapping("/api/auth/password")
    public MessageResponse changePassword(
            @AuthenticationPrincipal Long userId,
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        return new MessageResponse(authService.changePassword(userId, request));
    }

    @Operation(summary = "아이디 중복 확인")
    @GetMapping("/api/auth/check-username")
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
    @PostMapping("/api/auth/logout")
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
                .path("/api/auth")
                .maxAge(0)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(new MessageResponse("로그아웃이 완료되었습니다."));
    }
}
