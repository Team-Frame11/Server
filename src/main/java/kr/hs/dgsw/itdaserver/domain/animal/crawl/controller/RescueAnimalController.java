package kr.hs.dgsw.itdaserver.domain.animal.crawl.controller;


import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.main.RescueAnimalInfo;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.mix.MixResponse;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.MixChangeService;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.RescuesAnimalService;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.service.RescuAnimalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rescue")
@RequiredArgsConstructor
public class RescueAnimalController {

    private final RescuesAnimalService rescuesAnimalService;
    private final MixChangeService mixChangeService;

    @PostMapping("/crawl")
    public ResponseEntity<Void> crawlApiAnimal() throws Exception{
        rescuesAnimalService.fetchResueAnimals();

        return ResponseEntity.ok().build();
    }

    @PostMapping("/breed/change")
    public ResponseEntity<Void> changeBreed() {
        mixChangeService.mixChange();

        return ResponseEntity.status(201).build();
    }

    @PostMapping("/breed/callback")
    public ResponseEntity<Void> receiveBreed(@RequestBody MixResponse response){
        mixChangeService.applyBreeds(response);
        return ResponseEntity.ok().build();
    }
}
