package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SignupRequest(

        @NotBlank
        @jakarta.validation.constraints.Pattern(regexp = "[A-Za-z0-9_-]{43}")
        @io.swagger.v3.oas.annotations.media.Schema(description = "이메일 인증 확인 API가 반환한 일회용 토큰", accessMode = io.swagger.v3.oas.annotations.media.Schema.AccessMode.WRITE_ONLY)
        String emailVerificationToken,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(max = 255) String username,

        @NotBlank
        @Size(max = 255) String name,

        @NotNull
        @Past
        LocalDate birth,

        @NotBlank
        @Size(max = 255) String gender,

        @NotBlank
        @Size(min = 8, max = 72) String password
) {

}
