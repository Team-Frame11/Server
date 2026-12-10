package kr.hs.dgsw.itdaserver.domain.animal.search.dto.response;

import java.time.Instant;

public record SurveyStatusResponse(boolean isCheck, Instant lastCompletedAt) {
}
