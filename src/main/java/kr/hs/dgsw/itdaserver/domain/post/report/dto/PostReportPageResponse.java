package kr.hs.dgsw.itdaserver.domain.post.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportReason;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportStatus;

import java.time.Instant;
import java.util.List;

public record PostReportPageResponse(
        List<Item> items,
        @Schema(description = "0부터 시작하는 응답 페이지 번호", example = "0") int page,
        @Schema(example = "20") int size,
        @Schema(example = "1") long totalElements,
        @Schema(example = "1") int totalPages
) {
    public record Item(
            @Schema(example = "42") Long id,
            @Schema(example = "123") Long postId,
            @Schema(example = "FALSE_INFORMATION") PostReportReason reason,
            @Schema(example = "RECEIVED") PostReportStatus status,
            @Schema(example = "2026-11-17T09:00:00Z") Instant createdAt
    ) {
    }
}
