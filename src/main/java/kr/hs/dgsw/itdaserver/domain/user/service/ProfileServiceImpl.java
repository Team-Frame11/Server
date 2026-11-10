package kr.hs.dgsw.itdaserver.domain.user.service;

import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateUsernameException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.domain.user.dto.request.UpdateProfileRequest;
import kr.hs.dgsw.itdaserver.domain.user.dto.response.ProfileResponse;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.port.ProfileService;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import kr.hs.dgsw.itdaserver.global.s3.ImageStorage;
import java.io.IOException;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileServiceImpl implements ProfileService {
    private static final Logger log = LoggerFactory.getLogger(ProfileServiceImpl.class);
    private final UserRepository users;
    private final ImageStorage images;
    public ProfileServiceImpl(UserRepository users, ImageStorage images) {
        this.users = users;
        this.images = images;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse get(Long userId) { return ProfileResponse.from(findUser(userId)); }

    @Override
    @Transactional
    public ProfileResponse update(Long userId, UpdateProfileRequest request) {
        User user = lockUser(userId);
        if (!user.getUsername().equals(request.username()) && users.existsByUsername(request.username())) {
            throw new DuplicateUsernameException();
        }
        user.updateProfile(request.name(), request.username(), request.birth(), request.gender());
        // 동시 아이디 변경의 중복도 DB 제약 조건으로 검사한다.
        users.flush();
        return ProfileResponse.from(user);
    }

    @Override
    @Transactional
    public ProfileResponse updateImage(Long userId, MultipartFile image) {
        if (image == null || image.isEmpty()) throw new IllegalArgumentException("사진이 없습니다.");
        if (image.getSize() > 5 * 1024 * 1024) throw new IllegalArgumentException("프로필 사진은 5MB 이하여야 합니다.");
        byte[] bytes;
        try { bytes = image.getBytes(); }
        catch (IOException exception) { throw new IllegalArgumentException("사진을 읽을 수 없습니다."); }
        String type = detectType(bytes);
        if (!type.equals(image.getContentType())) throw new IllegalArgumentException("사진 내용과 형식이 일치하지 않습니다.");
        User user = lockUser(userId);
        String oldUrl = user.getProfileImageUrl();
        String newUrl = images.upload(bytes, type, "profiles");
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                // DB 반영 결과에 따라 사용하지 않는 파일만 정리한다.
                if (status == STATUS_ROLLED_BACK) deleteSafely(newUrl);
                else if (status == STATUS_COMMITTED) deleteSafely(oldUrl);
            }
        });
        user.changeProfileImage(newUrl);
        users.flush();
        return ProfileResponse.from(user);
    }

    @Override
    @Transactional
    public ProfileResponse deleteImage(Long userId) {
        User user = lockUser(userId);
        String oldUrl = user.getProfileImageUrl();
        user.changeProfileImage(null);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) deleteSafely(oldUrl);
            }
        });
        return ProfileResponse.from(user);
    }

    private void deleteSafely(String url) {
        if (url == null) return;
        try { images.delete(url); }
        catch (RuntimeException exception) {
            // 파일 정리 실패가 이미 완료된 프로필 변경을 실패로 보이게 하지 않는다.
            log.warn("이전 프로필 사진 정리에 실패했습니다.");
        }
    }

    private String detectType(byte[] bytes) {
        if (bytes.length >= 3 && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255) return "image/jpeg";
        byte[] png = {(byte)137, 80, 78, 71, 13, 10, 26, 10};
        if (bytes.length >= 8 && Arrays.equals(Arrays.copyOf(bytes, 8), png)) return "image/png";
        if (bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') return "image/webp";
        throw new IllegalArgumentException("JPG·PNG·WEBP 형식의 사진만 사용할 수 있습니다.");
    }

    private User lockUser(Long id) {
        return users.findForUpdate(id).orElseThrow(InvalidTokenException::new);
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(InvalidTokenException::new);
    }
}
