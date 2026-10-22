package kr.hs.dgsw.itdaserver.domain.animal.crawl.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "rescue_info")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RescueInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Long id;


    @Column(unique = true)
    private String number;
    @Column
    private String location;
    private String center;
    private String organ;
    private String centernumber;

    @Builder
    public RescueInfo(String number, String location, String center, String organ, String centernumber){
        this.number = number;
        this.location = location;
        this.center = center;
        this.organ = organ;
        this.centernumber = centernumber;
    }
}
