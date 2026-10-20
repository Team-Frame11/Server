package kr.hs.dgsw.itdaserver.domain.animal.match.repository;

import kr.hs.dgsw.itdaserver.domain.animal.match.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {
    Optional<Match> findByUserId(Long userId);
}