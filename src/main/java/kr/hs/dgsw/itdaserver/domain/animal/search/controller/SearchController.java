package kr.hs.dgsw.itdaserver.domain.animal.search.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.RecommendedBreedRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.AnimalDetailResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.ShelterResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SurveyStatusResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "05. 검색 API", description = "유기동물 검색·상세 조회, 보호소 목록 조회 및 추천 품종 저장·조회 API")
@Slf4j
@RestController
@RequestMapping("/api/searches")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @Operation(summary = "강아지 품종 목록 조회")
    @GetMapping("/animals/breeds")
    public ResponseEntity<List<String>> getDogBreeds() {
        return ResponseEntity.ok(searchService.getDogBreeds());
    }

    @Operation(summary = "보호 중인 동물이 있는 보호소 목록 조회")
    @GetMapping("/shelters")
    public ResponseEntity<List<ShelterResponse>> getShelters() {
        return ResponseEntity.ok(searchService.getShelters());
    }

    @Operation(summary = "유기동물 다중 조건 검색")
    @GetMapping("/animals")
    public ResponseEntity<Page<SearchResponse>> searchAnimals(
            @ParameterObject @ModelAttribute SearchRequest request,
            @ParameterObject @PageableDefault(size = 30, page = 0) Pageable pageable
    ) {
        log.info("유기견 검색 요청: 페이지={}", pageable.getPageNumber());
        Page<SearchResponse> results = searchService.searchAnimals(request, pageable);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "유기동물 상세 정보 조회")
    @GetMapping("/animals/{animalId}")
    public ResponseEntity<AnimalDetailResponse> getAnimalDetail(
            @PathVariable Long animalId
    ) {
        log.info("유기견 상세 조회 요청: animalId={}", animalId);
        AnimalDetailResponse result = searchService.getAnimalDetail(animalId);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "추천 품종 저장", description = "최근 검사 완료 시각부터 30일이 지나기 전에 다시 저장하면 409를 반환합니다.")
    @PostMapping("/animals/recommendation")
    public ResponseEntity<String> saveRecommendedBreed(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody RecommendedBreedRequest request
    ) {
        searchService.saveRecommendedBreed(userId, request.getBreed());
        return ResponseEntity.ok("AI 인터뷰 결과가 성공적으로 저장되었습니다.");
    }

    @Operation(summary = "저장된 추천 품종의 유기동물 조회")
    @GetMapping("/animals/recommendation")
    public ResponseEntity<Page<SearchResponse>> getRecommendedAnimals(
            @AuthenticationPrincipal Long userId,
            @ParameterObject @PageableDefault(size = 30, page = 0) Pageable pageable
    ) {
        return ResponseEntity.ok(searchService.getRecommendedAnimals(userId, pageable));
    }

    @Operation(summary = "내 검사 완료 여부 조회", description = "현재 검사 결과의 유효 여부와 마지막 완료 시각(UTC)을 반환합니다. 완료 시각을 알 수 없으면 null입니다.")
    @GetMapping("/animals/recommendation/status")
    public ResponseEntity<SurveyStatusResponse> getSurveyStatus(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(searchService.getSurveyStatus(userId));
    }
}
