package kr.hs.dgsw.itdaserver.global.crawl.scheduler;


import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MixChangeScheduler {



    @Scheduled(cron = "0 0 5 * * *", zone = "Asia/Seoul")
    public void mixChangeScheduler(){

    }
}
