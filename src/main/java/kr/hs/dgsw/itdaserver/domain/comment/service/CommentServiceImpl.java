package kr.hs.dgsw.itdaserver.domain.comment.service;

import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentListResponse;
import kr.hs.dgsw.itdaserver.domain.comment.dto.response.CommentResponse;
import kr.hs.dgsw.itdaserver.domain.comment.entity.PostComment;
import kr.hs.dgsw.itdaserver.domain.comment.port.CommentService;
import kr.hs.dgsw.itdaserver.domain.comment.repository.PostCommentRepository;
import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
import kr.hs.dgsw.itdaserver.domain.post.repository.PostRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final PostCommentRepository postCommentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public CommentListResponse getComments(Long postId) {
        return CommentListResponse.from(postCommentRepository.findByPost(findPost(postId)));
    }

    @Override
    @Transactional
    public CommentResponse makeComment(Long userId, Long postId, String comment) {
        Post post = findPost(postId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        PostComment postComment = PostComment.builder()
                .post(post)
                .comment(comment)
                .user(user)
                .build();
        postCommentRepository.save(postComment);
        return CommentResponse.from(postComment);
    }

    private Post findPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));
    }
}
