package kr.hs.dgsw.itdaserver.domain.analysis.dto.response;

import kr.hs.dgsw.itdaserver.domain.analysis.entity.UserAnalysis;

import java.time.LocalDateTime;

public record AnalysisResponse(
        Long userId,
        String content,
        LocalDateTime updatedAt
) {
    public static AnalysisResponse from(UserAnalysis analysis) {
        return new AnalysisResponse(analysis.getUserId(), analysis.getContent(), analysis.getUpdatedAt());
    }
}
