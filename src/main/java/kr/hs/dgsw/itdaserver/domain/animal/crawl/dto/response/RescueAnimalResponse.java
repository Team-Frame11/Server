package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.main.RescueAnimalBody;

import java.util.Map;


@JsonIgnoreProperties(ignoreUnknown = true)
public record RescueAnimalResponse(
        @JsonProperty("response") RescueAnimalBody response
) {
}
