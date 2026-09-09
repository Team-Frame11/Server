package kr.hs.dgsw.itdaserver.domain.match.entity;

import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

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

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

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
    private Integer recommendedEnergy;

    @Column(nullable = false)
    private Integer recommendedTrainability;

    @Column(nullable = false)
    private Integer recommendedSociability;
}