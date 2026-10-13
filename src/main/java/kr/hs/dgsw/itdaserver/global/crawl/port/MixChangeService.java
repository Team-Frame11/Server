package kr.hs.dgsw.itdaserver.global.crawl.port;

import kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix.MixResponse;

public interface MixChangeService {

    void mixChange();

    void applyBreeds(MixResponse mixResponse);
}
