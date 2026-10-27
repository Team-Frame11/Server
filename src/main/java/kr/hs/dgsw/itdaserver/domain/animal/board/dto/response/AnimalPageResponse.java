package kr.hs.dgsw.itdaserver.domain.animal.board.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record AnimalPageResponse(
        List<AnimalItemResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static AnimalPageResponse from(Page<AnimalItemResponse> page) {
        return new AnimalPageResponse(
                page.getContent(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
