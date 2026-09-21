package kr.hs.dgsw.itdaserver.domain.search.controller;

import kr.hs.dgsw.itdaserver.domain.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.domain.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/searches")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @PostMapping("/animals")
    public ResponseEntity<Page<SearchResponse>> searchAnimals(
            @RequestBody SearchRequest request,
            @PageableDefault(size = 30, page = 0) Pageable pageable
    ) {
        log.info("유기견 검색 요청: 페이지={}", pageable.getPageNumber());
        Page<SearchResponse> results = searchService.searchAnimals(request, pageable);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/matches/{userId}")
    public ResponseEntity<Page<SearchResponse>> searchBySavedInterview(
            @PathVariable Long userId,
            @PageableDefault(size = 30, page = 0) Pageable pageable
    ) {
        log.info("매칭 검색 요청: 유저ID={}, 페이지={}", userId, pageable.getPageNumber());
        Page<SearchResponse> results = searchService.searchByInterview(userId, pageable);
        return ResponseEntity.ok(results);
    }
}
