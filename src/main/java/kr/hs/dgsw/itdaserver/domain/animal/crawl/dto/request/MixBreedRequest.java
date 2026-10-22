package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.request;

import java.util.List;

public record MixBreedRequest(
        List<MixRequest> breeds
) {
}
