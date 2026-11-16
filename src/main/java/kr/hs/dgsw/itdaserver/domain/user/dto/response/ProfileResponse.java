package kr.hs.dgsw.itdaserver.domain.user.dto.response;

import java.time.LocalDate;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;

public record ProfileResponse(Long userId, String name, String username, String email,
                              LocalDate birth, String gender, String profileImageUrl) {
    public static ProfileResponse from(User user) {
        return new ProfileResponse(user.getId(), user.getName(), user.getUsername(),
                user.getEmail(), user.getBirth(), user.getGender(), user.getProfileImageUrl());
    }
}
