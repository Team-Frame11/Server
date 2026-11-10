package kr.hs.dgsw.itdaserver.domain.comment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.domain.comment.dto.request.CreateCommentRequest;
import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentListResponse;
import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentResponse;
import kr.hs.dgsw.itdaserver.domain.comment.port.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "03. 댓글 API", description = "게시글에 달리는 댓글 조회 및 작성 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "게시글 댓글 목록 조회")
    @GetMapping("/{id}/comments")
    public ResponseEntity<CommentListResponse> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.getComments(id));
    }

    @Operation(summary = "댓글 작성")
    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> makeComment(@PathVariable Long id,
                                                       @Valid @RequestBody CreateCommentRequest request,
                                                       @AuthenticationPrincipal Long userId) {
        return ResponseEntity.status(201).body(commentService.makeComment(userId, id, request.content()));
    }
}