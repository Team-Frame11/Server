package kr.hs.dgsw.itdaserver.domain.animal.search.dto.response;

import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
public class SearchPageResponse {

    private final List<SearchResponse> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean first;
    private final boolean last;
    private final boolean empty;

    private SearchPageResponse(Page<SearchResponse> result) {
        this.content = result.getContent();
        this.page = result.getNumber();
        this.size = result.getSize();
        this.totalElements = result.getTotalElements();
        this.totalPages = result.getTotalPages();
        this.first = result.isFirst();
        this.last = result.isLast();
        this.empty = result.isEmpty();
    }

    public static SearchPageResponse from(Page<SearchResponse> result) {
        return new SearchPageResponse(result);
    }

    public int getNumber() {
        return page;
    }
}
