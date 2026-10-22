package kr.hs.dgsw.itdaserver.domain.comment.dto.response;

import kr.hs.dgsw.itdaserver.domain.comment.entity.PostComment;

public record CommentItemResponse(
        String comment
) {
    public static CommentItemResponse from(PostComment postComment) {
        return new CommentItemResponse(postComment.getComment());
    }
}
