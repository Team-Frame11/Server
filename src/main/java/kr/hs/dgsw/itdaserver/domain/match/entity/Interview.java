package kr.hs.dgsw.itdaserver.domain.match.entity;

import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.*;

@Entity
@Table(name = "interviews")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(nullable = false)
    private String Breed;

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

    @Column(nullable = false)
    private Boolean neutered;
}