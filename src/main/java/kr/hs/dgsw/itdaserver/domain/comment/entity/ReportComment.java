package kr.hs.dgsw.itdaserver.domain.comment.entity;


import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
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


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id")
    private Post report;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Builder
    public ReportComment(Post report, String comment, User user){
        this.report = report;
        this.comment = comment;
        this.user = user;
    }

    public ReportComment update(String comment){
        this.comment = comment;
        return this;
    }
}
