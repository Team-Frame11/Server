package kr.hs.dgsw.itdaserver.domain.animal.search.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.RecommendedBreedRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.AnimalDetailResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchPageResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.ShelterResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SurveyStatusResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

    @Operation(summary = "유기동물 다중 조건 검색", description = "종류·품종·성별·기관·보호소·상태로 검색합니다. 상태를 생략하면 보호중인 동물만 조회하며, state와 status는 같은 상태 조건입니다.")
    @GetMapping("/animals")
    public ResponseEntity<SearchPageResponse> searchAnimals(
            @ParameterObject @ModelAttribute SearchRequest request,
            @Parameter(description = "페이지 번호 (0부터 시작)") @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "30") @Min(1) @Max(2000) int size,
            @Parameter(description = "정렬 기준: id, createdAt(ID 기준), breed. 예: id,desc") @ParameterObject Sort sort
    ) {
        log.info("유기견 검색 요청: 페이지={}", page);
        return ResponseEntity.ok(SearchPageResponse.from(
                searchService.searchAnimals(request, PageRequest.of(page, size, sort))));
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

    @Operation(summary = "유기동물 모자이크 설정 전환", description = "관리자만 hide 값을 반전할 수 있습니다. true이면 사진에 모자이크를 적용할 상태입니다.")
    @PutMapping("/animals/{animalId}")
    public ResponseEntity<Void> setHide(@PathVariable Long animalId) {
        searchService.setHide(animalId);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "추천 품종 저장")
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
    public ResponseEntity<SearchPageResponse> getRecommendedAnimals(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "페이지 번호 (0부터 시작)") @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "30") @Min(1) @Max(2000) int size,
            @Parameter(description = "정렬 기준: id, createdAt(ID 기준), breed. 예: id,desc") @ParameterObject Sort sort
    ) {
        return ResponseEntity.ok(SearchPageResponse.from(
                searchService.getRecommendedAnimals(userId, PageRequest.of(page, size, sort))));
    }

    @Operation(summary = "내 검사 완료 여부 조회", description = "로그인한 사용자의 추천 품종 저장 여부를 반환합니다.")
    @GetMapping("/animals/recommendation/status")
    public ResponseEntity<SurveyStatusResponse> getSurveyStatus(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new SurveyStatusResponse(searchService.isSurveyComplete(userId)));
    }
}
