package kr.hs.dgsw.itdaserver.domain.user.port;

import kr.hs.dgsw.itdaserver.domain.user.dto.request.UpdateProfileRequest;
import kr.hs.dgsw.itdaserver.domain.user.dto.response.ProfileResponse;

public interface ProfileService {
    ProfileResponse updateImage(Long userId, org.springframework.web.multipart.MultipartFile image);
    ProfileResponse deleteImage(Long userId);
    ProfileResponse get(Long userId);
    ProfileResponse update(Long userId, UpdateProfileRequest request);
}
