package kr.hs.dgsw.itdaserver.domain.crud.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@Component
public class ReportImageStorage {

    public static final String URL_PREFIX = "/uploads/";

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/gif", "gif",
            "image/webp", "webp"
    );

    private final Path uploadDir;

    public ReportImageStorage(@Value("${upload.dir:uploads}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public String save(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("사진이 없습니다.");
        }
        String extension = EXTENSIONS.get(image.getContentType());
        if (extension == null) {
            throw new IllegalArgumentException("지원하지 않는 사진 형식입니다.");
        }
        String fileName = UUID.randomUUID() + "." + extension;
        try (InputStream inputStream = image.getInputStream()) {
            Files.createDirectories(uploadDir);
            Files.copy(inputStream, uploadDir.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("사진 저장에 실패했습니다.", e);
        }
        return URL_PREFIX + fileName;
    }

    public Path getUploadDir() {
        return uploadDir;
    }
}
