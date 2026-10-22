package kr.hs.dgsw.itdaserver.domain.post.dto.response;

import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDateTime;

public record PostItemResponse(
        Long id,
        String breed,
        String gender,
        int age,
        float weight,
        String color,
        String comment,
        LocalDateTime date,
        String location,
        String contact,
        String content,
        String type,
        String imageUrl
) {
    public static PostItemResponse from(Post report) {
        return new PostItemResponse(
                report.getId(),
                report.getBreed(),
                report.getGender(),
                report.getAge(),
                report.getWeight(),
                report.getColor(),
                report.getComment(),
                report.getDate(),
                report.getLocation(),
                report.getContact(),
                report.getContent(),
                report.getType(),
                toFullUrl(report.getImageUrl())
        );
    }

    private static String toFullUrl(String path) {
        if (path == null || path.startsWith("http://") || path.startsWith("https://")) {
            return path;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(path)
                .toUriString();
    }
}
