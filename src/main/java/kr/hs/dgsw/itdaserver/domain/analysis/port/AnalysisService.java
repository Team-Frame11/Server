package kr.hs.dgsw.itdaserver.domain.analysis.port;

import kr.hs.dgsw.itdaserver.domain.analysis.dto.request.SaveAnalysisRequest;
import kr.hs.dgsw.itdaserver.domain.analysis.dto.response.AnalysisResponse;

public interface AnalysisService {
    AnalysisResponse save(SaveAnalysisRequest request);

    AnalysisResponse findByUserId(Long userId);
}
