package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record SignupRequest(

        @NotBlank
        @Email
        String email,

        @NotBlank
        String username,

        @NotBlank
        String name,

        @NotNull
        @Past
        LocalDate birth,

        @NotBlank
        String gender,

        @NotBlank
        String password
) {

}
