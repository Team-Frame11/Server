package kr.hs.dgsw.itdaserver.domain.crud.dto.response;

import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDateTime;

public record ReportItemResponse(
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
    public static ReportItemResponse from(Report report) {
        return new ReportItemResponse(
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
