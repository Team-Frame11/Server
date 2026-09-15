package kr.hs.dgsw.itdaserver.domain.animal.repository;

import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RescueInfoRepository extends JpaRepository<RescueInfo, Long> {
}
