package kr.hs.dgsw.itdaserver.domain.match.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_interview")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class AiInterview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Boolean isPassed;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(nullable = false)
    private Integer recommendedShedding;

    @Column(nullable = false)
    private Integer recommendedPlayfulness;

    @Column(nullable = false)
    private Integer recommendedBarking;

    @Column(nullable = false)
    private Integer recommendedHumanFriendly;
}