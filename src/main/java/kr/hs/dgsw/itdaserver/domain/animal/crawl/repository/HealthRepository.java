package kr.hs.dgsw.itdaserver.domain.animal.crawl.repository;

import kr.hs.dgsw.itdaserver.domain.animal.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.entity.Health;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HealthRepository extends JpaRepository<Health, Long> {
    Optional<Health> findByAnimal(Animal animal);
}
