package kr.hs.dgsw.itdaserver.domain.post.repository;

import jakarta.persistence.LockModeType;
import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {

    List<Post> findByUser(User user);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select post from Post post where post.id = :id")
    Optional<Post> findByIdForReport(Long id);
}
