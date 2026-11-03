package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

public record EmailVerificationConfirmRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{8}")
        @Schema(description = "메일의 8자 인증 코드. 대소문자 구분", accessMode = Schema.AccessMode.WRITE_ONLY) String code
) {}
