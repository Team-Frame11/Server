package kr.hs.dgsw.itdaserver.domain.auth.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.Instant;


@Entity
@Table(name = "refresh_tokens")
@Getter
public class RefreshToken {
    @Id
    private String jti;

    private Long userId;

    private Instant expiresAt;

    protected RefreshToken() {}

    public RefreshToken(String jti, Long userId, Instant expiresAt) {
        this.jti = jti;
        this.userId = userId;
        this.expiresAt = expiresAt;
    }
}
