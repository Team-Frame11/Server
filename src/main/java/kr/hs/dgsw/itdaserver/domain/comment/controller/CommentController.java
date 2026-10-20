package kr.hs.dgsw.itdaserver.domain.comment.controller;




import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.comment.domain.repository.ReportCommentRepository;
import kr.hs.dgsw.itdaserver.domain.comment.port.CommentService;
import kr.hs.dgsw.itdaserver.domain.comment.dto.request.CreateCommentRequest;
import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentListResponse;
import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentResponse;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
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
    public ResponseEntity<CommentListResponse> viewComment(@PathVariable Long id){
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));
        List<ReportComment> list = reportCommentRepository.findByReport(report);

        CommentListResponse commentListResponse = CommentListResponse.from(list);
        return ResponseEntity.ok().body(commentListResponse);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> makeComment(@PathVariable Long id,
                                                     @Valid @RequestBody CreateCommentRequest responseComment,
                                                     @AuthenticationPrincipal Long userId){
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        ReportComment reportComment = commentService.makeComment(user, report, responseComment.content());
        return ResponseEntity.status(201).body(CommentResponse.from(reportComment));
    }

//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteComment(@PathVariable Long id){
//        reportCommentRepository.deleteById(id);
//
//        return ResponseEntity.ok().build();
//    }
}
