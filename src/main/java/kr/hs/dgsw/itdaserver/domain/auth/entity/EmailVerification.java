package kr.hs.dgsw.itdaserver.domain.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.Instant;

@Entity
@Table(name = "email_verifications")
@Getter
public class EmailVerification {
    @Id
    private String email;
    @Column(nullable = false, length = 64)
    private String codeHash;
    @Column(length = 64)
    private String proofHash;
    @Column(nullable = false)
    private Instant expiresAt;
    @Column(nullable = false)
    private int attempts;
    @Column(nullable = false)
    private boolean consumed;

    protected EmailVerification() {}

    public EmailVerification(String email, String codeHash, Instant expiresAt) {
        this.email = email;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
    }

    public void issue(String codeHash, Instant expiresAt) {
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.proofHash = null;
        this.attempts = 0;
        this.consumed = false;
    }

    public boolean confirm(String hash, String proofHash, Instant now) {
        if (consumed || this.proofHash != null || !expiresAt.isAfter(now) || attempts >= 5) return false;
        attempts++;
        if (!codeHash.equals(hash)) return false;
        this.proofHash = proofHash;
        this.expiresAt = now.plusSeconds(600);
        return true;
    }

    public boolean consume(String hash, Instant now) {
        if (consumed || proofHash == null || !proofHash.equals(hash) || !expiresAt.isAfter(now)) return false;
        consumed = true;
        return true;
    }
}
