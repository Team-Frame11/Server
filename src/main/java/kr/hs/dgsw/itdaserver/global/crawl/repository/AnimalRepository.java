package kr.hs.dgsw.itdaserver.global.crawl.repository;


import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.entity.RescueInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnimalRepository extends JpaRepository<Animal, Long> {
    Optional<Animal> findByRescueInfo(RescueInfo rescueInfo);


    List<Animal> findByKindNm(String kindNm);
}
