package kr.hs.dgsw.itdaserver.domain.analysis.repository;

import kr.hs.dgsw.itdaserver.domain.analysis.entity.UserAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAnalysisRepository extends JpaRepository<UserAnalysis, Long> {
}
