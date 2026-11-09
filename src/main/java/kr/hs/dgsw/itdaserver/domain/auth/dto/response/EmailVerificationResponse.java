package kr.hs.dgsw.itdaserver.domain.auth.dto.response;

public record EmailVerificationResponse(String verificationToken, int expiresInSeconds) {}
