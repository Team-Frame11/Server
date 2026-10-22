package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.mix;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;
import java.util.Objects;

public record MixInfoResponse(
        Long id,
        String breed
) {
}
