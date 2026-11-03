package kr.hs.dgsw.itdaserver.domain.auth.dto.request;

import jakarta.validation.constraints.*;

public record EmailVerificationRequest(@NotBlank @Email @Size(max = 255) String email) {}
