package kr.hs.dgsw.itdaserver.domain.crud.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReportRequest(

        @NotBlank @Size(max = 255) String type,
        @Size(max = 255) String breed,
        @Size(max = 255) String gender,
        @NotNull @PositiveOrZero Integer age,
        @NotNull @PositiveOrZero Float weight,
        @Size(max = 255) String color,
        @Size(max = 255) String comment,
        LocalDate date,
        @Size(max = 255) String location,
        @Size(max = 255) String contact,
        @NotBlank @Size(max = 255) String content
) {
}
