package kr.hs.dgsw.itdaserver.domain.animal.entity;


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
    private String centerAddress;

    @Builder
    public RescueInfo(String number, String location, String center, String organ, String centernumber,
                      String centerAddress) {
        this.number = number;
        this.location = location;
        this.center = center;
        this.organ = organ;
        this.centernumber = centernumber;
        updateCenterAddress(centerAddress);
    }

    public void updateCenterAddress(String address) {
        if (address == null) {
            return;
        }
        String normalized = address.strip();
        if (!normalized.isEmpty() && !normalized.equals("정보 없음")) {
            this.centerAddress = normalized;
        }
    }
}
