package kr.hs.dgsw.itdaserver.domain.comment.service;

import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.comment.domain.repository.ReportCommentRepository;
import kr.hs.dgsw.itdaserver.domain.comment.port.CommentService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class CommentInfo implements CommentService {

    private final ReportCommentRepository reportCommentRepository;

    @Override
    public ReportComment makeComment(User user, Report report, String comment){
        ReportComment reportComment = ReportComment.builder()
                .report(report).comment(comment).user(user).build();

        reportCommentRepository.save(reportComment);

        return reportComment;
    }

    @Override
    public ReportComment updateComment(Long commentId, String comment){
        ReportComment reportComment = reportCommentRepository.findById(commentId).orElseThrow();
        ReportComment updateComment = reportComment.update(comment);

        return updateComment;
    }
}
