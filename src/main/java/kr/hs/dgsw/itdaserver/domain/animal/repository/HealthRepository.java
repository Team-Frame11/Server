package kr.hs.dgsw.itdaserver.domain.animal.repository;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Health;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface HealthRepository extends JpaRepository<Health, Long> {
    Optional<Health> findByAnimal(Animal animal);

    @Modifying
    @Query("delete from Health h where h.animal = :animal")
    int deleteByAnimal(@Param("animal") Animal animal);
}
