package kr.hs.dgsw.itdaserver.domain.report.repository;

import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long>, JpaSpecificationExecutor<Report> {

    Optional<Report> findById(Long id);
    List<Report> findByUser(User user);

    Long id(Long id);
}
