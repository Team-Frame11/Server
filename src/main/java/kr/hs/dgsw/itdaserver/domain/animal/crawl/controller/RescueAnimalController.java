package kr.hs.dgsw.itdaserver.domain.animal.crawl.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.AnimalBreedResponse;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.mix.MixResponse;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.MixChangeService;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.RescueAnimalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "06. 크롤링 API", description = "공공데이터 유기동물 수집 및 AI 믹스견 품종 분석 API")
@RestController
@RequestMapping("/api/rescue")
@RequiredArgsConstructor
public class RescueAnimalController {

    private final RescueAnimalService rescueAnimalService;
    private final MixChangeService mixChangeService;

    @Operation(summary = "유기동물 공공데이터 크롤링")
    @PostMapping("/crawl")
    public ResponseEntity<Void> crawlApiAnimal() throws Exception{
        rescueAnimalService.fetchRescueAnimals();

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "믹스견 품종 분석 요청")
    @PostMapping("/breed/change")
    public ResponseEntity<Void> changeBreed() {
        mixChangeService.mixChange();

        return ResponseEntity.status(201).build();
    }

    @Operation(summary = "AI 품종 분석 결과 콜백")
    @PostMapping("/breed/callback")
    public ResponseEntity<Void> receiveBreed(@RequestBody MixResponse response){
        mixChangeService.applyBreeds(response);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "품종들만 반환하는것")
    @GetMapping("/get/breed")
    public ResponseEntity<List<AnimalBreedResponse>> searchBreed() throws Exception{
        List<AnimalBreedResponse> animalBreedResponse = rescueAnimalService.searchBreed();

        return ResponseEntity.ok().body(animalBreedResponse);
    }
}