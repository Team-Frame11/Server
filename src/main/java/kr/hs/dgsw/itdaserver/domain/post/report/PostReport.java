package kr.hs.dgsw.itdaserver.domain.post.report;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "post_reports")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "original_post_id", nullable = false)
    private Long postId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_post_id")
    private Post post;

    @Column(nullable = false)
    private Long reporterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PostReportReason reason;

    @Column(length = 1000)
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PostReportStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    private Long processedByUserId;
    private Instant processedAt;

    @Column(length = 1000)
    private String adminNote;

    PostReport(Post post, Long reporterId, PostReportReason reason, String details) {
        this.post = post;
        this.postId = post.getId();
        this.reporterId = reporterId;
        this.reason = reason;
        this.details = details;
        this.status = PostReportStatus.RECEIVED;
        this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    void process(PostReportStatus status, Long adminId, String adminNote) {
        if (this.status != PostReportStatus.RECEIVED) {
            throw new PostReportConflictException("이미 처리된 신고입니다.");
        }
        if (status == PostReportStatus.RECEIVED) {
            throw new IllegalArgumentException("처리 완료 또는 기각을 선택해 주세요.");
        }
        this.status = status;
        this.processedByUserId = adminId;
        this.processedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        this.adminNote = adminNote;
    }
}
