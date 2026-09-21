package kr.hs.dgsw.itdaserver.domain.auth.controller;

import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.LoginRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.RefreshTokenRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.SignupRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.TokenResponse;
import kr.hs.dgsw.itdaserver.domain.auth.service.AuthService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
public class AuthController {
    private final AuthService authService;

    AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/signup")
    public String signup(
            @RequestBody
            @Valid
            SignupRequest request
    ) {
        return authService.signup(request);
    }

    @PostMapping("/auth/login")
    public TokenResponse login(
            @RequestBody
            @Valid
            LoginRequest request
    ) {
        return authService.login(request);
    }

    @PostMapping("/auth/refresh")
    public TokenResponse refresh(
            @RequestBody
            @Valid
            RefreshTokenRequest request
    ) {
        return authService.refresh(request);
    }

    @GetMapping("/auth/me")
    public Long me(
            @AuthenticationPrincipal
            Long userId
    ) {
        return userId;
    }
}
