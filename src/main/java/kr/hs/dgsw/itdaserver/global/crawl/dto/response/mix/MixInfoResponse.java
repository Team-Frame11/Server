package kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

public record MixInfoResponse(
        Map<String, String> map
) {
}
