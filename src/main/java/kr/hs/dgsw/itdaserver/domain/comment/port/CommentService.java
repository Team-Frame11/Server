package kr.hs.dgsw.itdaserver.domain.comment.port;

import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentListResponse;
import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentResponse;

public interface CommentService {

    CommentListResponse getComments(Long postId);

    CommentResponse makeComment(Long userId, Long postId, String comment);
}
