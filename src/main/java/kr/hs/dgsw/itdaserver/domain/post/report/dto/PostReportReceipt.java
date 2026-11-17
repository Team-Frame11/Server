package kr.hs.dgsw.itdaserver.domain.post.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportStatus;

public record PostReportReceipt(
        @Schema(example = "42") Long id,
        @Schema(example = "123") Long postId,
        @Schema(example = "RECEIVED") PostReportStatus status
) {
}
