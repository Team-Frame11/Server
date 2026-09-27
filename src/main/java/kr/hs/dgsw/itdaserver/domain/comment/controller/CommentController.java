package kr.hs.dgsw.itdaserver.domain.comment.controller;


import jakarta.transaction.Transactional;
import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.comment.domain.repository.ReportCommentRepository;
import kr.hs.dgsw.itdaserver.domain.comment.dto.request.CommentRequest;
import kr.hs.dgsw.itdaserver.domain.comment.dto.request.UpdateCommentRequest;
import kr.hs.dgsw.itdaserver.domain.comment.port.CommentService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reportComment")
public class CommentController {

    private final ReportRepository reportRepository;
    private final CommentService commentService;
    private final ReportCommentRepository reportCommentRepository;
    private final UserRepository userRepository;

    @PostMapping("/make/{reportId}")
    public ResponseEntity<ReportComment> makeReportComment(@PathVariable Long reportId,
                                                           @AuthenticationPrincipal User user,
                                                           @RequestBody CommentRequest commentRequest){
        Report report = reportRepository.findById(reportId).orElseThrow();

        ReportComment reportComment =  commentService.makeComment(user, report, commentRequest.info());

        return ResponseEntity.status(201).body(reportComment);
    }

    @GetMapping("/view/{reportId}")
    public ResponseEntity<List<ReportComment>> viewComment(@PathVariable Long reportId){
        Report report = reportRepository.findById(reportId).orElseThrow();

        List<ReportComment> reportComments = reportCommentRepository.findByReport(report).orElseThrow();

        return ResponseEntity.ok().body(reportComments);
    }


    @Transactional
    @PutMapping("/update/{commentId}")
    public ResponseEntity<ReportComment> updateReport(@PathVariable Long commentId,
                                                      @RequestBody UpdateCommentRequest updateCommentRequest,
                                                      @AuthenticationPrincipal Long userId){

        if(userRepository.findById(userId).isEmpty()){
            return ResponseEntity.notFound().build();
        }

        ReportComment update = commentService.updateComment(commentId, updateCommentRequest.updateComment());
        if(checkReal(userId, commentId)){
            return ResponseEntity.ok().body(update);
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @Transactional
    @DeleteMapping("/delete/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId,
                                              @AuthenticationPrincipal Long userId){

        if(checkReal(userId, commentId)){
            reportCommentRepository.deleteById(commentId);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    public Boolean checkReal(Long userId, Long reportCommentId){
        ReportComment reportComment = reportCommentRepository.findById(reportCommentId).orElseThrow();

        return reportComment.getUser().getId().equals(userId);
    }
}
