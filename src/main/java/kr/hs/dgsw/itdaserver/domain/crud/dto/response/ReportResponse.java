package kr.hs.dgsw.itdaserver.domain.crud.dto.response;

import kr.hs.dgsw.itdaserver.domain.report.entity.Report;

import java.time.LocalDate;
import java.time.LocalDateTime;


public record ReportResponse(
        String period,
        String dateOrder,
        String location,
        String breed,
        String search,
        int page,
        int size
) {}
