package kr.hs.dgsw.itdaserver.domain.comment.dto.response;

import kr.hs.dgsw.itdaserver.domain.comment.entity.PostComment;

import java.util.List;

public record CommentListResponse(
        List<CommentItemResponse> items
) {
    public static CommentListResponse from(List<PostComment> postComments) {
        return new CommentListResponse(postComments.stream().map(CommentItemResponse::from).toList());
    }
}
