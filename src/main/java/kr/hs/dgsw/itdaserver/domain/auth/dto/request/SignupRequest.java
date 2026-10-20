package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SignupRequest(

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
