package kr.hs.dgsw.itdaserver.domain.comment.dto.response;

import kr.hs.dgsw.itdaserver.domain.comment.entity.ReportComment;

public record CommentResponse(
        Long id,
        String comment
) {
    public static CommentResponse from(ReportComment reportComment) {
        return new CommentResponse(reportComment.getId(), reportComment.getComment());
    }
}
