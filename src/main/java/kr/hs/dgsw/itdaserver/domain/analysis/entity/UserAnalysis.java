package kr.hs.dgsw.itdaserver.domain.analysis.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_analyses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserAnalysis {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public UserAnalysis(Long userId, String content) {
        this.userId = userId;
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }

    public void overwrite(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }
}
