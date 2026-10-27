package kr.hs.dgsw.itdaserver.global.security.jwt;

public record AccessTokenInfo(
        Long userId,
        String role
) {
}
