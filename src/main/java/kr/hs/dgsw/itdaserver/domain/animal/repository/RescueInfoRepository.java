package kr.hs.dgsw.itdaserver.domain.animal.repository;

import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Set;

public interface RescueInfoRepository extends JpaRepository<RescueInfo, Long> {

    @Query("select r.number from RescueInfo r where r.number in :numbers")
    Set<String> findExistingNumbers(@Param("numbers") Collection<String> numbers);
}
