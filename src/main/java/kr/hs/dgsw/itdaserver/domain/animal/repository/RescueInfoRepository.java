package kr.hs.dgsw.itdaserver.domain.animal.repository;

import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RescueInfoRepository extends JpaRepository<RescueInfo, Long> {
    Optional<RescueInfo> findByNumber(String number);
}
