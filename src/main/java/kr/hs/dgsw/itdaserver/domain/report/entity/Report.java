package kr.hs.dgsw.itdaserver.domain.report.entity;

import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "reports")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String breed;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private Double weight;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private String comment;

    private LocalDate date;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String contact;

    @Column(nullable = false)
    private String content;
}