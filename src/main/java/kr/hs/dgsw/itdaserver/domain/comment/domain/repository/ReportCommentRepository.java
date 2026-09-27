package kr.hs.dgsw.itdaserver.domain.comment.domain.repository;

import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportCommentRepository extends JpaRepository<ReportComment, Long> {

    Optional<ReportComment> findByUserAndReport(User user, Report report);
    Optional<List<ReportComment>> findByReport(Report report);
}
