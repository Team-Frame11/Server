package kr.hs.dgsw.itdaserver.domain.crud.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record ReportPageResponse(
        List<ReportItemResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static ReportPageResponse from(Page<ReportItemResponse> page) {
        return new ReportPageResponse(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
