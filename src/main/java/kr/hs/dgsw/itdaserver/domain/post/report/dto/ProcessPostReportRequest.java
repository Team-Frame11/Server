package kr.hs.dgsw.itdaserver.domain.post.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportStatus;

public record ProcessPostReportRequest(
        @NotNull @Schema(allowableValues = {"RESOLVED", "REJECTED"}, example = "RESOLVED") PostReportStatus status,
        @Size(max = 1000) @Schema(example = "게시물 내용을 검토했습니다.") String adminNote
) {
}
