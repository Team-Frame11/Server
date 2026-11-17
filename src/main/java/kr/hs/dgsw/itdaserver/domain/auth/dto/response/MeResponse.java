package kr.hs.dgsw.itdaserver.domain.auth.dto.response;

import kr.hs.dgsw.itdaserver.domain.user.entity.UserRole;

public record MeResponse(
        Long userId,
        String name,
        String username,
        String email,
        UserRole role
) {
}
