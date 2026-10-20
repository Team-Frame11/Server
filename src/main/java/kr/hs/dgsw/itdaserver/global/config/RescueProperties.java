package kr.hs.dgsw.itdaserver.global.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rescue")
public record RescueProperties(
        String apiServiceKey,
        String aiServerUrl
) {
}
