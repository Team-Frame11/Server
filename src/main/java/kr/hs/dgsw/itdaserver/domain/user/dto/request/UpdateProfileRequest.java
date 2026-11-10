package kr.hs.dgsw.itdaserver.domain.user.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UpdateProfileRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String username,
        @NotNull @Past LocalDate birth,
        @NotBlank @Size(max = 255) String gender
) {}
