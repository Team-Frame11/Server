package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.mix;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MixResponse(
        @JsonProperty("breeds") List<MixInfoResponse> mixInfoResponses
        ) {
}
