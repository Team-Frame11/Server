package kr.hs.dgsw.itdaserver.domain.auth.repository;

import kr.hs.dgsw.itdaserver.domain.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    @Modifying
    @Query("delete from RefreshToken r where r.jti = :jti and r.userId = :userId")
    int revokeToken(@Param("jti") String jti, @Param("userId") Long userId);

    @Query("""
        delete from RefreshToken r
        where r.jti = :jti
        and r.userId = :userId
        and r.expiresAt > :now
        """
    )
    @Modifying
    int consumeToken(
            @Param("jti")
            String jti,

            @Param("userId")
            Long userId,

            @Param("now")
            Instant now
    );

    @Modifying
    @Query("delete from RefreshToken r where r.expiresAt <= :now")
    int deleteExpired(@Param("now") Instant now);
}
