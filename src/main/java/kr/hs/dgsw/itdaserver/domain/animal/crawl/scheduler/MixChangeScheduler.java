package kr.hs.dgsw.itdaserver.domain.animal.crawl.scheduler;


import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.MixChangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MixChangeScheduler {

    private final MixChangeService mixChangeService;


    @Scheduled(cron = "0 0 5 * * *", zone = "Asia/Seoul")
    public void mixChangeScheduler(){
        mixChangeService.mixChange();
    }
}
