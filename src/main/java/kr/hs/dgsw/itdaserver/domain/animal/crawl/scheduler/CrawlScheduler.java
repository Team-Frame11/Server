package kr.hs.dgsw.itdaserver.domain.animal.crawl.scheduler;


import kr.hs.dgsw.itdaserver.domain.animal.crawl.service.RescuAnimalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CrawlScheduler {

    private final RescuAnimalApi rescuAnimalApi;

    @Scheduled(cron = "0 0 4 * * *", zone = "Asia/Seoul")
    public void crawlRescueAnimals() throws Exception{
        rescuAnimalApi.fetchResueAnimals();
    }
}
