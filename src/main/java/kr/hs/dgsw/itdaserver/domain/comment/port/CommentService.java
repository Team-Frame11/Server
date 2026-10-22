package kr.hs.dgsw.itdaserver.domain.comment.port;

import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentListResponse;
import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentResponse;
import kr.hs.dgsw.itdaserver.domain.comment.entity.ReportComment;

public interface CommentService {

    CommentListResponse getComments(Long postId);

    CommentResponse makeComment(Long userId, Long postId, String comment);

    ReportComment updateComment(Long commentId, String updateComment);
}
