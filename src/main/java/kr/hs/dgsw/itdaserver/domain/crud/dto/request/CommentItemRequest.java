package kr.hs.dgsw.itdaserver.domain.crud.dto.request;

import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;

public record CommentItemRequest(
    String comment
) {
    public static CommentItemRequest from(ReportComment reportComment){
        return new CommentItemRequest(
                reportComment.getComment()
        );
    }
}
