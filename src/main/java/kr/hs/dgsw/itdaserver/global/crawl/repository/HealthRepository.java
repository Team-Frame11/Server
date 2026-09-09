package kr.hs.dgsw.itdaserver.global.crawl.repository;

import kr.hs.dgsw.itdaserver.global.crawl.entity.Health;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthRepository extends JpaRepository<Health, Long> {
}
