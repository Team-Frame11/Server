package kr.hs.dgsw.itdaserver.domain.crud.dto.request;

import java.time.LocalDate;

public record ReportRequest(

        String type,
        String breed,
        String gender,
        int age,
        float weight,
        String color,
        String comment,
        LocalDate date,
        String location,
        String contact,
        String content
) {
}
