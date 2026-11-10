package kr.hs.dgsw.itdaserver.domain.animal.repository;


import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.AnimalBreedResponse;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.request.MixRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AnimalRepository extends JpaRepository<Animal, Long> {
    Optional<Animal> findByRescueInfo(RescueInfo rescueInfo);

    @Query("select new kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.request.MixRequest(a.id, a.photourl) "
            + "from Animal a where a.kindNm = :kindNm")
    List<MixRequest> findMixRequestsByKindNm(@Param("kindNm") String kindNm);

    @Query("select a from Animal a join fetch a.rescueInfo r where r.number = :number")
    Optional<Animal> findByRescueNumber(@Param("number") String number);

    @EntityGraph(attributePaths = "rescueInfo")
    Page<Animal> findByState(String state, Pageable pageable);

    @EntityGraph(attributePaths = "rescueInfo")
    Page<Animal> findByStateAndUpKind(String state, String upKind, Pageable pageable);

    @EntityGraph(attributePaths = "rescueInfo")
    Optional<Animal> findWithRescueInfoById(Long id);

    @Query("select r.breed from Animal r")
    List<String> findBreed();

    @Query("select new kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.AnimalBreedResponse(r.number, a.breed) "
            + "from Animal a join a.rescueInfo r")
    List<AnimalBreedResponse> findBreedResponses();
}
