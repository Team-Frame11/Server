package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetEmailRequest(
        @NotBlank @Email @Size(max = 255)
        @Schema(description = "회원가입 시 등록한 이메일", example = "user@gmail.com")
        String email
) {
}
