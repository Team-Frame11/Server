package kr.hs.dgsw.itdaserver.domain.comment.domain.repository;

import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReportCommentRepository extends JpaRepository<ReportComment, Long> {

    Optional<ReportComment> findByUserAndReport(User user, Report report);
    List<ReportComment> findByReport(Report report);

    @Modifying
    @Query("delete from ReportComment c where c.report = :report")
    int deleteByReport(@Param("report") Report report);
}
