package kr.hs.dgsw.itdaserver.domain.match.entity;

import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.*;

@Entity
@Table(name = "matches")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(nullable = false)
    private String breed;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private Integer minAge;

    @Column(nullable = false)
    private Integer maxAge;

    @Column(nullable = false)
    private Double minWeight;

    @Column(nullable = false)
    private Double maxWeight;

    public void update(String feedback, String breed, String gender,
                       Integer minAge, Integer maxAge, Double minWeight, Double maxWeight) {
        this.feedback = feedback;
        this.breed = breed;
        this.gender = gender;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.minWeight = minWeight;
        this.maxWeight = maxWeight;
    }
}