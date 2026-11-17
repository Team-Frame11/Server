package kr.hs.dgsw.itdaserver.domain.post.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportReason;

public record CreatePostReportRequest(
        @NotNull @Schema(example = "FALSE_INFORMATION") PostReportReason reason,
        @Size(max = 1000) @Schema(description = "기타 사유를 선택한 경우 필수", example = "게시물의 발견 장소가 실제 장소와 다릅니다.")
        String details
) {
}
