package kr.hs.dgsw.itdaserver.domain.animal.crawl.scheduler;


import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.RescueAnimalService;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CrawlScheduler {

    private final RescueAnimalService rescueAnimalService;

    @Scheduled(cron = "0 0 4 * * *", zone = "Asia/Seoul")
    @SchedulerLock(name = "crawlRescueAnimals", lockAtMostFor = "30m", lockAtLeastFor = "1m")
    public void crawlRescueAnimals() throws Exception{
        rescueAnimalService.fetchRescueAnimals();
    }
}
