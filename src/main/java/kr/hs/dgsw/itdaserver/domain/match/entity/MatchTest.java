package kr.hs.dgsw.itdaserver.domain.match.entity;

import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.*;

@Entity
@Table(name = "match_test")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MatchTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Boolean isPassed;

    @Column(nullable = false)
    private Integer stabilityScore;

    @Column(nullable = false)
    private Integer lifestyleScore;

    @Column(nullable = false)
    private Integer controlScore;

    @Column(nullable = false)
    private Integer empathyScore;
}