package kr.hs.dgsw.itdaserver.domain.animal.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;

@Entity
@Table(name = "animals")
@DynamicUpdate
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rescue_info_id")
    private RescueInfo rescueInfo;

    @Column
    private String photourl;
    private String gender;
    private String breed;
    private String color;
    private String age;
    private Float weight;
    private Boolean neutering;
    private String kindNm;
    private String upKind;
    private String state;
    private LocalDate noticeStartDate;


    @Builder
    public Animal(String photourl,String gender,String breed,String color,String age, Float weight
                  ,Boolean neutering, RescueInfo rescueInfo, String kindNm, String upKind, String state, LocalDate noticeStartDate){
        this.photourl = photourl;
        this.gender = gender;
        this.breed = breed;
        this.color = color;
        this.age = age;
        this.weight =weight;
        this.neutering = neutering;
        this.rescueInfo = rescueInfo;
        this.upKind = upKind;
        this.state = state;
        this.noticeStartDate = noticeStartDate;

        this.kindNm = kindNm;
    }

    public void updateNoticeStartDate(LocalDate noticeStartDate) {
        if (noticeStartDate != null) {
            this.noticeStartDate = noticeStartDate;
        }
    }

    public void setBreed(String breed){
        this.breed = "[" + getUpKind() + "]" + " " + breed;
    }

    public void setKindNm(String kindNm){
        this.kindNm = kindNm;
    }
}
