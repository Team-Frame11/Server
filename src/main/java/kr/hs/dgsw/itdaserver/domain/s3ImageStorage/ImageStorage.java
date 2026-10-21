package kr.hs.dgsw.itdaserver.domain.s3ImageStorage;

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

    private final S3Client s3Client;
    private final String bucket;
    private final String region;

    public ImageStorage(S3Client s3Client, @Value("${aws.s3.bucket}") String bucket,
                        @Value("${aws.s3.region}") String region){
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.region = region;
    }

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/gif", "gif",
            "image/webp", "webp"
    );

    public String save(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("사진이 없습니다.");
        }
        String extension = EXTENSIONS.get(image.getContentType());
        if (extension == null) {
            throw new IllegalArgumentException("지원하지 않는 사진 형식입니다.");
        }
        String key = "reports/" + UUID.randomUUID() + "." + extension;
        try (InputStream inputStream = image.getInputStream()) {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .contentType(image.getContentType())
                            .build(),
                    RequestBody.fromInputStream(inputStream, image.getSize())
            );
        } catch (IOException e) {
            throw new UncheckedIOException("사진 저장에 실패했습니다.", e);
        }
        return "https://" + bucket + ".s3." + region + ".amazonaws.com/" + key;
    }

    public String upload(byte[] bytes, String contentType, String folder){
        String exetension = EXTENSIONS.get(contentType);
        if(exetension == null){
            throw new IllegalArgumentException("지원하지 않는 사진의 형식");
        }

        String key = folder + "/" + UUID.randomUUID()+"."+exetension;
        s3Client.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType).build(),
                RequestBody.fromBytes(bytes)
        );
        return "https://" + bucket + ".s3." + region + ".amazonaws.com/" + key;
    }

    public void delete(String imageUrl) {
        String prefix = "https://" + bucket + ".s3." + region + ".amazonaws.com/";
        if (imageUrl == null || !imageUrl.startsWith(prefix)) {
            return;
        }
        String key = imageUrl.substring(prefix.length());
        s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
    }
}
