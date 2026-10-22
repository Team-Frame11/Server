package kr.hs.dgsw.itdaserver.domain.auth.dto.response;

public record MeResponse(
        Long userId,
        String name,
        String username,
        String email
) {
}
