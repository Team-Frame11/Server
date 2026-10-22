package kr.hs.dgsw.itdaserver.domain.post.controller;

import jakarta.validation.Validator;
import kr.hs.dgsw.itdaserver.domain.post.dto.request.PostRequest;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostItemResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostSearchCondition;
import kr.hs.dgsw.itdaserver.domain.post.port.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final JsonMapper jsonMapper;
    private final Validator validator;

    @GetMapping
    public ResponseEntity<PostPageResponse> searchPosts(@ModelAttribute PostSearchCondition condition) {
        return ResponseEntity.ok(postService.searchPosts(condition));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostItemResponse> getPost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPost(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostItemResponse> makePost(@AuthenticationPrincipal Long userId,
                                                     @RequestPart("post") String post,
                                                     @RequestPart(value = "image", required = false) MultipartFile image) {
        return ResponseEntity.status(201).body(postService.makePost(userId, parsePostRequest(post), image));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<PostItemResponse> updatePost(@AuthenticationPrincipal Long userId,
                                                       @RequestPart("post") String post,
                                                       @RequestPart(value = "image", required = false) MultipartFile image,
                                                       @PathVariable Long id) {
        return ResponseEntity.ok(postService.updatePost(userId, id, parsePostRequest(post), image));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        postService.deletePost(userId, id);
        return ResponseEntity.ok().build();
    }

    private PostRequest parsePostRequest(String post) {
        PostRequest request;
        try {
            request = jsonMapper.readValue(post, PostRequest.class);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("게시글 형식이 올바르지 않습니다.", e);
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            throw new IllegalArgumentException("게시글 값을 확인해 주세요.");
        }
        return request;
    }
}
