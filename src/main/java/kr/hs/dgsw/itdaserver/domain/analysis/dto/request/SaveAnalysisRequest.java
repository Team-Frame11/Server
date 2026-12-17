package kr.hs.dgsw.itdaserver.domain.analysis.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SaveAnalysisRequest(
        @NotNull Long userId,
        @NotBlank String content
) {
}
