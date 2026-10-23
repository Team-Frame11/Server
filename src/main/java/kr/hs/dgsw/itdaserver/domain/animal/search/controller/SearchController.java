package kr.hs.dgsw.itdaserver.domain.animal.search.controller;

import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.AnimalDetailResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.service.SearchService;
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

    @GetMapping("/animals")
    public ResponseEntity<Page<SearchResponse>> searchAnimals(
            @ModelAttribute SearchRequest request,
            @PageableDefault(size = 30, page = 0) Pageable pageable
    ) {
        log.info("유기견 검색 요청: 페이지={}", pageable.getPageNumber());
        Page<SearchResponse> results = searchService.searchAnimals(request, pageable);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/animals/{animalId}")
    public ResponseEntity<AnimalDetailResponse> getAnimalDetail(
            @PathVariable Long animalId
    ) {
        log.info("유기견 상세 조회 요청: animalId={}", animalId);
        AnimalDetailResponse result = searchService.getAnimalDetail(animalId);
        return ResponseEntity.ok(result);
    }
}