package kr.hs.dgsw.itdaserver.domain.animal.search.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.AnimalDetailResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "05. 검색 API", description = "유기동물 다중 필터 검색 및 상세 정보 조회 API")
@Slf4j
@RestController
@RequestMapping("/api/v1/searches")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @Operation(summary = "유기동물 다중 조건 검색", description = "사용자가 선택한 필터 조건들을 조합하여 유기동물 목록을 동적으로 페이징 검색합니다.")
    @GetMapping("/animals")
    public ResponseEntity<Page<SearchResponse>> searchAnimals(
            @ParameterObject @ModelAttribute SearchRequest request,
            @ParameterObject @PageableDefault(size = 30, page = 0) Pageable pageable
    ) {
        log.info("유기견 검색 요청: 페이지={}", pageable.getPageNumber());
        Page<SearchResponse> results = searchService.searchAnimals(request, pageable);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "유기동물 상세 정보 조회", description = "선택한 유기동물의 기본 정보, 건강 정보, 구조/보호소 정보를 하나로 통합하여 반환합니다.")
    @GetMapping("/animals/{animalId}")
    public ResponseEntity<AnimalDetailResponse> getAnimalDetail(
            @PathVariable Long animalId
    ) {
        log.info("유기견 상세 조회 요청: animalId={}", animalId);
        AnimalDetailResponse result = searchService.getAnimalDetail(animalId);
        return ResponseEntity.ok(result);
    }
}