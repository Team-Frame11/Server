package kr.hs.dgsw.itdaserver.global.crawl.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.hs.dgsw.itdaserver.global.crawl.dto.response.main.RescueAnimalInfo;
import kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix.MixResponse;
import kr.hs.dgsw.itdaserver.global.crawl.port.MixChangeService;
import kr.hs.dgsw.itdaserver.global.crawl.port.RescuesAnimalService;
import kr.hs.dgsw.itdaserver.global.crawl.service.RescuAnimalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "06. 크롤링 API", description = "공공데이터 유기동물 수집 및 AI 믹스견 품종 분석 API")
@RestController
@RequestMapping("/api/rescue")
@RequiredArgsConstructor
public class RescueAnimalController {

    private final RescuesAnimalService rescuesAnimalService;
    private final MixChangeService mixChangeService;

    @Operation(summary = "유기동물 공공데이터 크롤링", description = "공공데이터 포털의 동물보호관리시스템 API를 호출하여 최신 유기동물 정보를 DB에 적재합니다.")
    @PostMapping("/crawl")
    public ResponseEntity<Void> crawlApiAnimal() throws Exception{
        rescuesAnimalService.fetchResueAnimals();

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "믹스견 품종 분석 요청", description = "DB에 저장된 믹스견/기타 품종 사진을 AI 모델 서버로 전송하여 품종 판별을 요청합니다.")
    @PostMapping("/breed/change")
    public ResponseEntity<Void> changeBreed() {
        mixChangeService.mixChange();

        return ResponseEntity.status(201).build();
    }

    @Operation(summary = "AI 품종 분석 결과 콜백 (Webhook)", description = "AI 서버에서 분석이 완료된 믹스견의 실제 품종 데이터를 전달받아 DB를 업데이트합니다.")
    @PostMapping("/breed/callback")
    public ResponseEntity<Void> receiveBreed(@RequestBody MixResponse response){
        mixChangeService.applyBreeds(response);
        return ResponseEntity.ok().build();
    }
}