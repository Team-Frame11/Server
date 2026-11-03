package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordResetRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{8}")
        @Schema(description = "메일로 받은 8자 일회용 재설정 토큰", accessMode = Schema.AccessMode.WRITE_ONLY)
        String token,

        @NotBlank @Size(min = 8, max = 72)
        @Schema(description = "새 비밀번호. UTF-8 기준 72바이트 이하", accessMode = Schema.AccessMode.WRITE_ONLY)
        String newPassword
) {
}
