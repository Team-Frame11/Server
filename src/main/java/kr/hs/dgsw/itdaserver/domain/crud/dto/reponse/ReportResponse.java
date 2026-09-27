package kr.hs.dgsw.itdaserver.domain.crud.dto.reponse;

import kr.hs.dgsw.itdaserver.domain.report.entity.Report;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        String email,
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
        String type
) {

    public static ReportResponse from(Report report){
        return new ReportResponse(
                report.getId(),
                report.getUser().getEmail(),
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
                report.getType()
        );
    }
}
