package kr.hs.dgsw.itdaserver.domain.auth.service;

public record IssuedTokens(
        String accessToken,
        String refreshToken
) {
}
