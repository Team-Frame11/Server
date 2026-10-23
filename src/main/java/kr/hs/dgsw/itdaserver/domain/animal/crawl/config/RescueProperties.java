package kr.hs.dgsw.itdaserver.domain.animal.crawl.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rescue")
public record RescueProperties(
        String apiServiceKey,
        String aiServerUrl
) {
}
