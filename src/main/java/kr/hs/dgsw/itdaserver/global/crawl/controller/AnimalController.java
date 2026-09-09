package kr.hs.dgsw.itdaserver.global.crawl.controller;


import kr.hs.dgsw.itdaserver.global.crawl.service.AnimalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/animals")
@RequiredArgsConstructor
public class AnimalController {
    private final AnimalService animalService;

    @PostMapping("/crawl")
    public String crawl() throws Exception{
        animalService.crawlAndSave();
        return "크롤링 성공";
    }
}