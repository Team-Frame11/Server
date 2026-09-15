package kr.hs.dgsw.itdaserver.domain.match.repository;

import kr.hs.dgsw.itdaserver.domain.match.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AiInterviewRepository extends JpaRepository<Interview, Long> {
    Optional<Interview> findByUserId(Long userId);
}