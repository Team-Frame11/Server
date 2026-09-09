package kr.hs.dgsw.itdaserver.domain.animal.entity;

import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.breed.entity.Breed;
import lombok.*;

@Entity
@Table(name = "animals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String breed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "breed_id")
    private Breed matchBreed;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isMixed = false;

    @Column(columnDefinition = "TEXT")
    private String mixRatio;

    @Column(nullable = false)
    private String photoUrl;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private Double weight;

    @Column(nullable = false)
    private Boolean neutering;
}