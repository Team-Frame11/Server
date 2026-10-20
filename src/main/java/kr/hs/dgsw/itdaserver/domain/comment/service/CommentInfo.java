package kr.hs.dgsw.itdaserver.domain.comment.service;

import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.comment.domain.repository.ReportCommentRepository;
import kr.hs.dgsw.itdaserver.domain.comment.port.CommentService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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
    @Transactional
    public ReportComment updateComment(Long commentId, String comment){
        ReportComment reportComment = reportCommentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("댓글을 찾을 수 없습니다."));
        ReportComment updateComment = reportComment.update(comment);

        return updateComment;
    }
}
