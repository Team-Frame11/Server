package kr.hs.dgsw.itdaserver.domain.comment.dto.response;

import kr.hs.dgsw.itdaserver.domain.comment.entity.PostComment;

public record CommentResponse(
        Long id,
        String comment
) {
    public static CommentResponse from(PostComment postComment) {
        return new CommentResponse(postComment.getId(), postComment.getComment());
    }
}
