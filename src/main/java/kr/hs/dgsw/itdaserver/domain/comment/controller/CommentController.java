package kr.hs.dgsw.itdaserver.domain.comment.controller;




import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.comment.domain.repository.ReportCommentRepository;
import kr.hs.dgsw.itdaserver.domain.comment.port.CommentService;
import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ResponseComment;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.CommentRequest;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class CommentController {

    private final ReportRepository reportRepository;
    private final ReportCommentRepository reportCommentRepository;
    private final CommentService commentService;
    private final UserRepository userRepository;

    @GetMapping("/{id}/comments")
    public ResponseEntity<CommentRequest> viewComment(@PathVariable Long id){
        Report report = reportRepository.findById(id).orElseThrow();
        List<ReportComment> list = reportCommentRepository.findByReport(report);

        CommentRequest commentRequest = CommentRequest.from(list);
        return ResponseEntity.ok().body(commentRequest);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<ReportComment> makeComment(@PathVariable Long id,
                                                     @RequestBody ResponseComment responseComment,
                                                     @AuthenticationPrincipal Long userId){
        Report report = reportRepository.findById(id).orElseThrow();

        User user = userRepository.findById(userId).orElseThrow();
        ReportComment reportComment = commentService.makeComment(user, report, responseComment.content());
        return ResponseEntity.status(201).body(reportComment);
    }

//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteComment(@PathVariable Long id){
//        reportCommentRepository.deleteById(id);
//
//        return ResponseEntity.ok().build();
//    }
}
