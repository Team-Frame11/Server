package kr.hs.dgsw.itdaserver.global.crawl.dto.request;

import java.util.List;

public record MixBreedRequest(
        List<MixRequest> breeds
) {

}
