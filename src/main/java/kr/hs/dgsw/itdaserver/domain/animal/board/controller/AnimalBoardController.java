package kr.hs.dgsw.itdaserver.domain.animal.board.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.hs.dgsw.itdaserver.domain.animal.board.dto.response.AnimalBoardDetailResponse;
import kr.hs.dgsw.itdaserver.domain.animal.board.dto.response.AnimalPageResponse;
import kr.hs.dgsw.itdaserver.domain.animal.board.service.AnimalBoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "07. 유기동물 게시판 API", description = "보호 중인 유기동물 목록 및 상세 조회 API")
@RestController
@RequestMapping("/api/v1/animals")
@RequiredArgsConstructor
public class AnimalBoardController {

    private final AnimalBoardService animalBoardService;

    @Operation(summary = "보호 중인 유기동물 목록 조회")
    @GetMapping
    public ResponseEntity<AnimalPageResponse> getAnimals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type
    ) {
        return ResponseEntity.ok(animalBoardService.getAnimals(page, size, type));
    }

    @Operation(summary = "유기동물 상세 조회")
    @GetMapping("/{animalId}")
    public ResponseEntity<AnimalBoardDetailResponse> getAnimal(@PathVariable Long animalId) {
        return ResponseEntity.ok(animalBoardService.getAnimal(animalId));
    }
}
