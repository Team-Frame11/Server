package kr.hs.dgsw.itdaserver.global.crawl.controller;


import kr.hs.dgsw.itdaserver.global.crawl.service.RescueAnimalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rescue")
@RequiredArgsConstructor
public class RescueAnimalController {

    private final RescueAnimalService rescueAnimalService;

    @PostMapping("/crawl")
    public String crawl() throws Exception{
        rescueAnimalService.fetchResueAnimals();
        return "조회 완료";
    }
}
