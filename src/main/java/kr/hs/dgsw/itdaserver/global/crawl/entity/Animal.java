package kr.hs.dgsw.itdaserver.global.crawl.entity;


import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "animals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Long id;

    @OneToOne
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


    @Builder
    public Animal(String photourl,String gender,String breed,String color,String age, Float weight
                  ,Boolean neutering, RescueInfo rescueInfo, String kindNm, String upKind){
        this.photourl = photourl;
        this.gender = gender;
        this.breed = breed;
        this.color = color;
        this.age = age;
        this.weight =weight;
        this.neutering = neutering;
        this.rescueInfo = rescueInfo;
        this.upKind = upKind;

        this.kindNm = kindNm;
    }

    @Transactional
    public void setBreed(String breed){
        this.breed = "[" + getUpKind() + "]" + " " + breed;
    }

    public void setKindNm(String breed){
        this.kindNm = kindNm;
    }
}
