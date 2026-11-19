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
    @Column(length = 50)
    private String desertionNo;

    @Builder
    public RescueInfo(String number, String location, String center, String organ, String centernumber,
                      String centerAddress, String desertionNo) {
        this.number = number;
        this.location = location;
        this.center = center;
        this.organ = organ;
        this.centernumber = centernumber;
        updateCenterAddress(centerAddress);
        updateDesertionNo(desertionNo);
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

    public void updateDesertionNo(String desertionNo) {
        if (desertionNo == null) {
            return;
        }
        String normalized = desertionNo.strip();
        if (normalized.matches("[0-9]{1,50}")) {
            this.desertionNo = normalized;
        }
    }

    public String getSourceUrl() {
        return desertionNo == null ? null
                : "https://www.animal.go.kr/front/awtis/public/publicDtl.do?desertionNo="
                + desertionNo + "&menuNo=1000000055";
    }
}
