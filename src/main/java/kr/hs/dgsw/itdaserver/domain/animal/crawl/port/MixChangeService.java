package kr.hs.dgsw.itdaserver.domain.animal.crawl.port;

import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.mix.MixResponse;

public interface MixChangeService {

    void mixChange();

    void applyBreeds(MixResponse mixResponse);
}
