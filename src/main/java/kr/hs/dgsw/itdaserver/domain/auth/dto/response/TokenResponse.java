package kr.hs.dgsw.itdaserver.domain.auth.dto.response;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
