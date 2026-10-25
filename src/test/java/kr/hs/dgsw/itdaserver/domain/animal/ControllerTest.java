package kr.hs.dgsw.itdaserver.domain.animal;

import kr.hs.dgsw.itdaserver.domain.s3ImageStorage.ImageStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ControllerTest {

    private static final String BUCKET = "test-bucket";
    private static final String REGION = "ap-northeast-2";
    private static final String PREFIX = "https://test-bucket.s3.ap-northeast-2.amazonaws.com/";

    private S3Client s3Client;
    private ImageStorage imageStorage;

    @BeforeEach
    void setUp() {
        s3Client = mock(S3Client.class);
        imageStorage = new ImageStorage(s3Client, BUCKET, REGION);
    }

    @Test
    void 사진을_올리면_S3에_업로드하고_주소를_돌려준다() {
        MockMultipartFile image = new MockMultipartFile(
                "image", "dog.png", "image/png", new byte[]{1, 2, 3});

        String url = imageStorage.save(image);

        ArgumentCaptor<PutObjectRequest> captor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(captor.capture(), any(RequestBody.class));
        PutObjectRequest request = captor.getValue();

        assertThat(request.bucket()).isEqualTo(BUCKET);
        assertThat(request.key()).startsWith("reports/").endsWith(".png");
        assertThat(request.contentType()).isEqualTo("image/png");
        assertThat(url).isEqualTo(PREFIX + request.key());
    }

    @Test
    void 사진이_없으면_예외가_나고_S3에_올리지_않는다() {
        assertThatThrownBy(() -> imageStorage.save(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("사진이 없습니다.");

        verifyNoInteractions(s3Client);
    }

    @Test
    void 지원하지_않는_형식이면_예외가_난다() {
        MockMultipartFile text = new MockMultipartFile(
                "image", "a.txt", "text/plain", new byte[]{1});

        assertThatThrownBy(() -> imageStorage.save(text))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(s3Client);
    }

    @Test
    void 우리_버킷_주소면_key를_뽑아서_삭제한다() {
        imageStorage.delete(PREFIX + "reports/abc.png");

        ArgumentCaptor<DeleteObjectRequest> captor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client).deleteObject(captor.capture());
        assertThat(captor.getValue().key()).isEqualTo("reports/abc.png");
    }

    @Test
    void 우리_버킷_주소가_아니면_삭제하지_않는다() {
        imageStorage.delete("/uploads/old.png");
        imageStorage.delete(null);

        verifyNoInteractions(s3Client);
    }
}