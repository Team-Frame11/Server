package kr.hs.dgsw.itdaserver.domain.report.entity;


import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.*;
import jakarta.persistence.EntityListeners;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Entity
@Table(name = "report")
@Getter
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "breed")
    private String breed;

    @Column(name = "gender")
    private String gender;

    @Column(name = "age")
    private int age;

    @Column(name = "weight")
    private float weight;

    @Column(name = "color")
    private String color;

    @Column(name = "comment")
    private String comment;

    @CreatedDate
    @Column(name = "date")
    private LocalDateTime date;

    @Column(name = "location")
    private String location;

    @Column(name = "contact")
    private String contact;

    @Column(name = "content")
    private String content;

    @Column(name = "type")
    private String type;

    @Column(name = "image_url")
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Builder
    public Report(String breed, String gender, int age, float weight, String color, String comment,
                  String location, String contact, String content, String type, String imageUrl, User user){
        this.breed = breed;
        this.gender = gender;
        this.age =age;
        this.weight =weight;
        this.color = color;
        this.comment =comment;
        this.location = location;
        this.contact = contact;
        this.content = content;
        this.type = type;
        this.imageUrl = imageUrl;
        this.user = user;
    }

    public Report update(ReportRequest request, String imageUrl){
        this.breed = request.breed();
        this.gender = request.gender();
        this.age = request.age();
        this.weight = request.weight();
        this.color = request.color();
        this.comment = request.comment();
        this.location = request.location();
        this.contact = request.contact();
        this.content = request.content();
        this.type = request.type();
        this.imageUrl = imageUrl;
        return this;
    }
}
