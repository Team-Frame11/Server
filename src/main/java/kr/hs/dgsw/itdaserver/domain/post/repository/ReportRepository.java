package kr.hs.dgsw.itdaserver.domain.post.repository;

import kr.hs.dgsw.itdaserver.domain.post.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long>, JpaSpecificationExecutor<Report> {

    List<Report> findByUser(User user);
}
