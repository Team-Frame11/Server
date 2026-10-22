package kr.hs.dgsw.itdaserver.domain.comment.repository;

import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
import kr.hs.dgsw.itdaserver.domain.comment.entity.PostComment;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostCommentRepository extends JpaRepository<PostComment, Long> {

    Optional<PostComment> findByUserAndPost(User user, Post post);
    List<PostComment> findByPost(Post post);

    @Modifying
    @Query("delete from PostComment c where c.post = :post")
    int deleteByPost(@Param("post") Post post);
}
