package kr.hs.dgsw.itdaserver.domain.animal.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rescue_info")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RescueInfo {

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "animal_id")
    private Animal animal;

    @Column(nullable = false)
    private String noticeNumber;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String center;

    @Column(nullable = false)
    private String organ;

    @Column(nullable = false)
    private String centerNumber;
}