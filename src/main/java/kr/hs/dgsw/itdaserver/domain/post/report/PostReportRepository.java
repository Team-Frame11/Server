package kr.hs.dgsw.itdaserver.domain.post.report;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

interface PostReportRepository extends JpaRepository<PostReport, Long> {

    Page<PostReport> findByStatus(PostReportStatus status, Pageable pageable);

    boolean existsByReporterIdAndPostId(Long reporterId, Long postId);

    @EntityGraph(attributePaths = "post")
    Optional<PostReport> findWithPostById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select report from PostReport report where report.id = :id")
    Optional<PostReport> findByIdForUpdate(Long id);
}
