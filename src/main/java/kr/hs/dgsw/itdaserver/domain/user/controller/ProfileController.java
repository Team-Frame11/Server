package kr.hs.dgsw.itdaserver.domain.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.domain.user.dto.request.UpdateProfileRequest;
import kr.hs.dgsw.itdaserver.domain.user.dto.response.ProfileResponse;
import kr.hs.dgsw.itdaserver.domain.user.port.ProfileService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "02. 내 프로필 API", description = "내 프로필 조회, 정보 수정 및 프로필 사진 관리 API")
@RestController
@RequestMapping("/api/users/me")
public class ProfileController {
    private final ProfileService profiles;
    public ProfileController(ProfileService profiles) { this.profiles = profiles; }

    @Operation(summary = "내 프로필 조회")
    @GetMapping
    public ResponseEntity<ProfileResponse> get(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profiles.get(userId));
    }

    @Operation(summary = "내 프로필 변경", description = "이름·아이디·생년월일·성별을 모두 전달합니다. 이메일과 비밀번호는 변경하지 않습니다. 아이디 변경 후 새 아이디로 로그인합니다.")
    @PatchMapping
    public ResponseEntity<ProfileResponse> update(@AuthenticationPrincipal Long userId,
                                                  @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profiles.update(userId, request));
    }

    @Operation(summary = "내 프로필 사진 변경", description = "multipart/form-data의 image 파일. JPG·PNG·WEBP, 최대 5MB. 사진 교체 후 전체 프로필을 반환합니다.")
    @PutMapping(value = "/image", consumes = "multipart/form-data")
    public ResponseEntity<ProfileResponse> updateImage(@AuthenticationPrincipal Long userId,
            @RequestPart("image") org.springframework.web.multipart.MultipartFile image) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profiles.updateImage(userId, image));
    }

    @Operation(summary = "내 프로필 사진 삭제", description = "기본 사진으로 되돌립니다. profileImageUrl이 null이면 웹에서 기본 이미지를 표시합니다.")
    @DeleteMapping("/image")
    public ResponseEntity<ProfileResponse> deleteImage(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profiles.deleteImage(userId));
    }
}
