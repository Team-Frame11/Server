package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record ChangePasswordRequest(
        @NotBlank
        @Schema(description = "현재 비밀번호", example = "CurrentPass123!", accessMode = Schema.AccessMode.WRITE_ONLY)
        String currentPassword,

        @NotBlank
        @Size(min = 8, max = 72)
        @Schema(description = "새 비밀번호. 8~72자이며 UTF-8 기준 72바이트 이하", example = "NewPass456!", accessMode = Schema.AccessMode.WRITE_ONLY)
        String newPassword
        ) {
}
