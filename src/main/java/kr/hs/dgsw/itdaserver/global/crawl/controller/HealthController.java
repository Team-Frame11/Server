package kr.hs.dgsw.itdaserver.global.crawl.controller;


import kr.hs.dgsw.itdaserver.global.crawl.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/health")
public class HealthController {

    private final HealthService healthService;


    @PostMapping("crawl")
    public String crawl() throws Exception{
        healthService.saveHealth();

        return "건강 크롤링 성공";
    }
}
