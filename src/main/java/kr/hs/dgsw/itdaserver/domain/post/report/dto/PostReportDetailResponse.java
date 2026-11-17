package kr.hs.dgsw.itdaserver.domain.post.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostItemResponse;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportReason;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportStatus;

import java.time.Instant;

public record PostReportDetailResponse(
        @Schema(example = "42") Long id,
        @Schema(example = "123") Long postId,
        @Schema(example = "17") Long reporterId,
        @Schema(example = "FALSE_INFORMATION") PostReportReason reason,
        @Schema(example = "게시물의 발견 장소가 실제 장소와 다릅니다.") String details,
        @Schema(example = "RESOLVED") PostReportStatus status,
        @Schema(example = "2026-11-17T09:00:00Z") Instant createdAt,
        @Schema(description = "접수 상태에서는 null", example = "7") Long processedByUserId,
        @Schema(description = "접수 상태에서는 null", example = "2026-11-17T09:10:00Z") Instant processedAt,
        @Schema(example = "게시물 내용을 검토했습니다.") String adminNote,
        @Schema(description = "현재 게시물. 게시물이 삭제된 경우 null") PostItemResponse post
) {
}
