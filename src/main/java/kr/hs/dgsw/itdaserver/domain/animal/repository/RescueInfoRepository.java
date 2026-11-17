package kr.hs.dgsw.itdaserver.domain.animal.repository;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RescueInfoRepository extends JpaRepository<RescueInfo, Long> {

    interface ExistingNotice {
        RescueInfo getRescueInfo();
        Animal getAnimal();
    }

    @Query("""
            select r as rescueInfo, a as animal from RescueInfo r
            left join Animal a on a.rescueInfo = r
            where r.number in :numbers
            """)
    List<ExistingNotice> findExistingNotices(@Param("numbers") Collection<String> numbers);

    Optional<RescueInfo> findByNumber(String number);

    @Modifying
    @Query("delete from RescueInfo r where r.number = :number")
    int deleteByNumber(@Param("number") String number);

    @Query("select r.number from RescueInfo r")
    List<String> findByNoticeNumber();
}
