package kr.hs.dgsw.itdaserver.domain.comment.port;

import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;

public interface CommentService {

    ReportComment makeComment(User user, Report report, String comment);

    ReportComment updateComment(Long commentId, String updateComment);
}
