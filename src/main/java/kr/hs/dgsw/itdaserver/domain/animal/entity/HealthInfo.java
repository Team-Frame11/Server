package kr.hs.dgsw.itdaserver.domain.animal.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "health_info")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class HealthInfo {

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "animal_id")
    private Animal animal;

    @Column(nullable = false)
    private Boolean heart;

    @Column(nullable = false)
    private Boolean parvo;

    @Column(nullable = false)
    private Boolean corona;

    @Column(nullable = false)
    private Boolean canine;
}