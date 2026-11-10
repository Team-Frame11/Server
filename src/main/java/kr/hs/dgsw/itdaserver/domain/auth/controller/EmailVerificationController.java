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
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.EmailVerificationRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.request.EmailVerificationConfirmRequest;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.EmailVerificationResponse;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MessageResponse;
import kr.hs.dgsw.itdaserver.domain.auth.service.EmailVerificationService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "01. 인증 API")
@SecurityRequirements
@RestController
@RequestMapping("/api/auth/email/verification")
public class EmailVerificationController {
    private final EmailVerificationService service;
    public EmailVerificationController(EmailVerificationService service) { this.service = service; }

    @Operation(summary = "회원가입 이메일 인증 메일 요청", description = "8자 코드, 유효기간 10분. 이메일당 60초, IP당 시간당 10회. 가입 여부와 발송 결과는 노출하지 않습니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "요청 접수. 실제 발송 성공 보장 없음"),
            @ApiResponse(responseCode = "400", description = "요청 검증 실패"),
            @ApiResponse(responseCode = "503", description = "발신 계정 설정 미완료")
    })
    @PostMapping("/request")
    public ResponseEntity<MessageResponse> request(@Valid @RequestBody EmailVerificationRequest request,
                                                   HttpServletRequest http) {
        if (!service.request(request.email(), http.getRemoteAddr())) {
            return ResponseEntity.status(503).cacheControl(CacheControl.noStore())
                    .body(new MessageResponse("이메일 인증 메일 서비스가 준비되지 않았습니다."));
        }
        return ResponseEntity.accepted().cacheControl(CacheControl.noStore())
                .body(new MessageResponse("인증 가능한 이메일이라면 인증 안내가 발송됩니다."));
    }

    @Operation(summary = "회원가입 이메일 인증 코드 확인", description = "이메일별 코드 오입력 5회, IP별 시간당 30회 제한. 성공 시 회원가입용 일회용 토큰 반환. 토큰 유효기간 10분.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "인증 성공",
                    content = @Content(schema = @Schema(implementation = EmailVerificationResponse.class))),
            @ApiResponse(responseCode = "400", description = "잘못된·만료된·이미 확인한 코드 또는 5회 오입력"),
            @ApiResponse(responseCode = "429", description = "확인 시도 제한 초과")
    })
    @PostMapping("/confirm")
    public ResponseEntity<?> confirm(@Valid @RequestBody EmailVerificationConfirmRequest request,
                                     HttpServletRequest http) {
        if (!service.allowAttempt(http.getRemoteAddr())) {
            return ResponseEntity.status(429).cacheControl(CacheControl.noStore())
                    .body(new MessageResponse("인증 시도가 너무 많습니다. 잠시 후 다시 시도해 주세요."));
        }
        String proof = service.confirm(request.email(), request.code());
        if (proof == null) {
            return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
                    .body(new MessageResponse("인증 코드가 유효하지 않거나 만료되었습니다."));
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new EmailVerificationResponse(proof, 600));
    }
}
