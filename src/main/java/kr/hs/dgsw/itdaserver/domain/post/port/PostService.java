package kr.hs.dgsw.itdaserver.domain.post.port;

import kr.hs.dgsw.itdaserver.domain.post.dto.request.PostRequest;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostItemResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostSearchCondition;
import org.springframework.web.multipart.MultipartFile;

public interface PostService {

    PostPageResponse searchPosts(PostSearchCondition condition);

    PostItemResponse getPost(Long postId);

    PostItemResponse makePost(Long userId, PostRequest request, MultipartFile image);

    PostItemResponse updatePost(Long userId, Long postId, PostRequest request, MultipartFile image);

    void deletePost(Long userId, Long postId);
}
