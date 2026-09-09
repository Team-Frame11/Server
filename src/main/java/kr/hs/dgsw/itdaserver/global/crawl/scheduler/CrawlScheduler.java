package kr.hs.dgsw.itdaserver.global.crawl.scheduler;


import kr.hs.dgsw.itdaserver.global.crawl.service.RescueAnimalService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class CrawlScheduler {

    private final RescueAnimalService rescueAnimalService;

    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.DAYS)
    public void crawlRescueAnimals() throws Exception{
        rescueAnimalService.fetchResueAnimals();

    }
}
