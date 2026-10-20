package kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MixResponse(
        @JsonProperty("breeds") List<MixInfoResponse> mixInfoResponses
        ) {
}
