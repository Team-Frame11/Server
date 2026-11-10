package kr.hs.dgsw.itdaserver.domain.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.PasswordResetEmailRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.PasswordResetRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MessageResponse;
import kr.hs.dgsw.itdaserver.domain.auth.port.PasswordResetService;
import kr.hs.dgsw.itdaserver.domain.auth.repository.PasswordResetRateLimiter;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "01. 인증 API")
@RestController
@RequestMapping("/api/auth/password/reset")
@SecurityRequirements
public class PasswordResetController {
    private final PasswordResetService passwordResetService;

    private final PasswordResetRateLimiter rateLimiter;

    public PasswordResetController(PasswordResetService passwordResetService, PasswordResetRateLimiter rateLimiter) {
        this.passwordResetService = passwordResetService;
        this.rateLimiter = rateLimiter;
    }

    @Operation(summary = "비밀번호 재설정 메일 요청", description = "로그인 없이 가입한 이메일로 재설정 토큰을 요청합니다. "
            + "가입 여부, 재요청 제한 또는 메일 전송 결과와 관계없이 동일한 202 안내를 반환합니다. "
            + "이메일당 60초 간격, IP당 시간당 10회로 제한합니다. 토큰은 15분 동안 유효합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "요청 접수. 메일 발송 성공을 보장하지 않음"),
            @ApiResponse(responseCode = "400", description = "잘못된 이메일 형식 또는 필수 값 누락"),
            @ApiResponse(responseCode = "503", description = "발신 계정 미설정")
    })
    @PostMapping("/request")
    public ResponseEntity<MessageResponse> requestReset(
            @RequestBody @Valid PasswordResetEmailRequest request,
            HttpServletRequest httpRequest
    ) {
        passwordResetService.requestReset(request.email(), httpRequest.getRemoteAddr());
        return ResponseEntity.accepted().cacheControl(CacheControl.noStore())
                .body(new MessageResponse("가입된 이메일이라면 비밀번호 재설정 안내가 발송됩니다."));
    }

    @Operation(summary = "비밀번호 재설정", description = "메일로 받은 8자 일회용 토큰과 새 비밀번호를 전달합니다. "
            + "새 토큰을 재발급하면 이전 토큰은 무효화됩니다. 성공한 토큰은 재사용할 수 없습니다. "
            + "새 비밀번호는 8~72자, UTF-8 기준 72바이트 이하입니다. 기존 로그인 토큰은 폐기하지 않습니다. 재설정 시도는 IP당 시간당 30회로 제한합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "비밀번호 재설정 완료",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "400", description = "만료·사용된·잘못된 토큰 또는 비밀번호 검증 실패"),
            @ApiResponse(responseCode = "429", description = "IP당 시간당 30회 재설정 시도 초과")
    })
    @PostMapping
    public ResponseEntity<MessageResponse> resetPassword(@RequestBody @Valid PasswordResetRequest request,
                                                          HttpServletRequest httpRequest) {
        if (!rateLimiter.allowResetAttempt(httpRequest.getRemoteAddr())) {
            return ResponseEntity.status(429).cacheControl(CacheControl.noStore())
                    .body(new MessageResponse("재설정 시도가 너무 많습니다. 잠시 후 다시 시도해 주세요."));
        }
        passwordResetService.resetPassword(request);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new MessageResponse("비밀번호가 재설정되었습니다. 새 비밀번호로 로그인해 주세요."));
    }
}
