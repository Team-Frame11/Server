package kr.hs.dgsw.itdaserver.domain.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_details")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserDetail {

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String livingSpace;

    @Column(nullable = false)
    private Integer absence;

    @Column(nullable = false)
    private Boolean hasChild;

    @Column(nullable = false)
    private Integer housemateCount;

    @Column(nullable = false)
    private Integer petCount;

    @Column(nullable = false)
    private Integer experienceYears;

    @Column(nullable = false)
    private Boolean hasAllergy;

    public void update(String livingSpace, Integer absence, Boolean hasChild, Integer housemateCount,
                       Integer petCount, Integer experienceYears, Boolean hasAllergy) {
        this.livingSpace = livingSpace;
        this.absence = absence;
        this.hasChild = hasChild;
        this.housemateCount = housemateCount;
        this.petCount = petCount;
        this.experienceYears = experienceYears;
        this.hasAllergy = hasAllergy;
    }
}