package kr.hs.dgsw.itdaserver.domain.comment.domain.entity;


import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.*;

@Entity
@Table(name = "report_comment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReportComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;


    @ManyToOne
    @JoinColumn(name = "reoport_id")
    private Report report;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Builder
    public ReportComment(Report report, String comment, User user){
        this.report = report;
        this.comment = comment;
        this.user = user;
    }

    @Transactional
    public ReportComment update(String comment){
        this.comment = comment;
        return this;
    }
}
