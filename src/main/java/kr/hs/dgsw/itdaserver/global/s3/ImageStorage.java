package kr.hs.dgsw.itdaserver.global.s3;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.UUID;

@Component
public class ImageStorage {

    private static final String POST_FOLDER = "reports";

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/gif", "gif",
            "image/webp", "webp"
    );

    private final S3Client s3Client;
    private final String bucket;
    private final String urlPrefix;

    public ImageStorage(S3Client s3Client,
                        @Value("${aws.s3.bucket}") String bucket,
                        @Value("${aws.s3.region}") String region) {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.urlPrefix = "https://" + bucket + ".s3." + region + ".amazonaws.com/";
    }

    public String save(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("사진이 없습니다.");
        }
        try (InputStream inputStream = image.getInputStream()) {
            return put(POST_FOLDER, image.getContentType(),
                    RequestBody.fromInputStream(inputStream, image.getSize()));
        } catch (IOException e) {
            throw new UncheckedIOException("사진 저장에 실패했습니다.", e);
        }
    }

    public String upload(byte[] bytes, String contentType, String folder) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("사진이 없습니다.");
        }
        return put(folder, contentType, RequestBody.fromBytes(bytes));
    }

    public void delete(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith(urlPrefix)) {
            return;
        }
        String key = imageUrl.substring(urlPrefix.length());
        s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
    }

    private String put(String folder, String contentType, RequestBody body) {
        String extension = contentType == null ? null : EXTENSIONS.get(contentType);
        if (extension == null) {
            throw new IllegalArgumentException("지원하지 않는 사진 형식입니다.");
        }
        String key = folder + "/" + UUID.randomUUID() + "." + extension;
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType(contentType)
                        .build(),
                body
        );
        return urlPrefix + key;
    }
}
