package kr.hs.dgsw.itdaserver.domain.animal.repository;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.match.dto.request.MatchRequest;

import java.util.List;

public interface AnimalRepositoryCustom {

    List<Animal> findMatchCandidates(MatchRequest condition);
}
