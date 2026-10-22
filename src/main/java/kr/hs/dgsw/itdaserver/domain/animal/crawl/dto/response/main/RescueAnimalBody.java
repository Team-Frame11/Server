package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.main;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;


@JsonIgnoreProperties(ignoreUnknown = true)
public record RescueAnimalBody(
        @JsonProperty("header") RescueAnimalHeader header,
        @JsonProperty("body") RescueAnimalItems body
        ) {
}
