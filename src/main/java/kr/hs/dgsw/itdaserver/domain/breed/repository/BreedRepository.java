package kr.hs.dgsw.itdaserver.domain.breed.repository;

import kr.hs.dgsw.itdaserver.domain.breed.entity.Breed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BreedRepository extends JpaRepository<Breed, Long> {

    @Query("SELECT b FROM Breed b WHERE b.nameKo = :name OR b.nameEn = :name")
    Optional<Breed> findByAnyName(@Param("name") String name);
}

