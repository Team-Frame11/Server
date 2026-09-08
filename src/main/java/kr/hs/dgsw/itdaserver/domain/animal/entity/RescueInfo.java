package kr.hs.dgsw.itdaserver.domain.animal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RescueInfo {

    @Column(nullable = false, unique = true)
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