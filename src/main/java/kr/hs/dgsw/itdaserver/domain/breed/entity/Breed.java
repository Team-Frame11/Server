package kr.hs.dgsw.itdaserver.domain.breed.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "breeds")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Breed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nameEn;

    @Column(nullable = false)
    private String nameKo;

    @Column(nullable = false)
    private Integer goodWithChildren;

    @Column(nullable = false)
    private Integer goodWithOtherDogs;

    @Column(nullable = false)
    private Integer shedding;

    @Column(nullable = false)
    private Integer goodWithStrangers;

    @Column(nullable = false)
    private Integer playfulness;

    @Column(nullable = false)
    private Integer trainability;

    @Column(nullable = false)
    private Integer energy;

    @Column(nullable = false)
    private Integer barking;
}