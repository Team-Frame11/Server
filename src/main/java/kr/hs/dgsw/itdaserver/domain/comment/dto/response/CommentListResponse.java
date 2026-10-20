package kr.hs.dgsw.itdaserver.domain.comment.dto.response;

import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;

import java.util.List;

public record CommentListResponse(
        List<CommentItemResponse> items
) {
    public static CommentListResponse from(List<ReportComment> reportComments) {
        return new CommentListResponse(reportComments.stream().map(CommentItemResponse::from).toList());
    }
}
