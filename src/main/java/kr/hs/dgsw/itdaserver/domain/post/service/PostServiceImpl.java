package kr.hs.dgsw.itdaserver.domain.post.service;

import kr.hs.dgsw.itdaserver.domain.comment.repository.PostCommentRepository;
import kr.hs.dgsw.itdaserver.domain.post.dto.request.PostRequest;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostItemResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostSearchCondition;
import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
import kr.hs.dgsw.itdaserver.domain.post.port.PostService;
import kr.hs.dgsw.itdaserver.domain.post.repository.PostRepository;
import kr.hs.dgsw.itdaserver.domain.post.repository.PostSpecification;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.entity.UserRole;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import kr.hs.dgsw.itdaserver.global.s3.ImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final PostCommentRepository postCommentRepository;
    private final UserRepository userRepository;
    private final ImageStorage imageStorage;

    @Override
    @Transactional(readOnly = true)
    public PostPageResponse searchPosts(PostSearchCondition condition) {
        Sort.Direction direction = "asc".equalsIgnoreCase(condition.dateOrder())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        int page = Math.max(condition.page() - 1, 0);
        int size = condition.size() > 0 ? Math.min(condition.size(), 100) : 10;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "date"));

        return PostPageResponse.from(postRepository
                .findAll(PostSpecification.search(condition), pageable)
                .map(PostItemResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public PostItemResponse getPost(Long postId) {
        return PostItemResponse.from(findPost(postId));
    }

    @Override
    @Transactional
    public PostItemResponse makePost(Long userId, PostRequest request, MultipartFile image) {
        User user = findUser(userId);
        String imageUrl = imageStorage.save(image);
        deleteImageOnRollback(imageUrl);
        Post post = Post.builder()
                .breed(request.breed())
                .gender(request.gender())
                .age(request.age())
                .weight(request.weight())
                .color(request.color())
                .comment(request.comment())
                .location(request.location())
                .contact(request.contact())
                .content(request.content())
                .type(request.type())
                .imageUrl(imageUrl)
                .user(user)
                .build();
        postRepository.save(post);
        return PostItemResponse.from(post);
    }

    @Override
    @Transactional
    public PostItemResponse updatePost(Long userId, Long postId, PostRequest request, MultipartFile image) {
        Post post = findPost(postId);
        if (!isOwner(post, userId)) {
            throw new AccessDeniedException("본인이 작성한 글만 수정할 수 있습니다.");
        }
        String oldImageUrl = post.getImageUrl();
        String imageUrl = oldImageUrl;
        if (image != null && !image.isEmpty()) {
            imageUrl = imageStorage.save(image);
            deleteImageOnRollback(imageUrl);
            deleteImageAfterCommit(oldImageUrl);
        }
        post.update(request, imageUrl);
        return PostItemResponse.from(post);
    }

    @Override
    @Transactional
    public void deletePost(Long userId, Long postId) {
        Post post = findPost(postId);
        User requester = findUser(userId);
        if (!isOwner(post, userId) && requester.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("본인이 작성한 글만 삭제할 수 있습니다.");
        }
        postCommentRepository.deleteByPost(post);
        postRepository.delete(post);
        deleteImageAfterCommit(post.getImageUrl());
    }

    private Post findPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
    }

    private boolean isOwner(Post post, Long userId) {
        return post.getUser() != null && Objects.equals(post.getUser().getId(), userId);
    }

    private void deleteImageOnRollback(String imageUrl) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    imageStorage.delete(imageUrl);
                }
            }
        });
    }

    private void deleteImageAfterCommit(String imageUrl) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                imageStorage.delete(imageUrl);
            }
        });
    }
}
