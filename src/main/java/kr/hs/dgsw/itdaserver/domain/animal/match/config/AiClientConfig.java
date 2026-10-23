package kr.hs.dgsw.itdaserver.domain.animal.match.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import kr.hs.dgsw.itdaserver.global.http.HttpClients;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class AiClientConfig {
    @Value("${ai.server.url}")
    private String aiServerUrl;

    @Bean
    public RestClient aiRestClient() {
        return HttpClients.withTimeout(Duration.ofSeconds(60))
                .baseUrl(aiServerUrl)
                .build();
    }
}
