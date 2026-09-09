package kr.hs.dgsw.itdaserver.domain.animal.repository;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnimalRepository extends JpaRepository<Animal, Long>, AnimalRepositoryCustom {
}
