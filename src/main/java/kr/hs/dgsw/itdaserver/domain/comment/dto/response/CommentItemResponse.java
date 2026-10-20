package kr.hs.dgsw.itdaserver.domain.comment.dto.response;

import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;

public record CommentItemResponse(
        String comment
) {
    public static CommentItemResponse from(ReportComment reportComment) {
        return new CommentItemResponse(reportComment.getComment());
    }
}
