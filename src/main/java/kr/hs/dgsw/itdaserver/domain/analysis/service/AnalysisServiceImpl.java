package kr.hs.dgsw.itdaserver.domain.analysis.service;

import kr.hs.dgsw.itdaserver.domain.analysis.dto.request.SaveAnalysisRequest;
import kr.hs.dgsw.itdaserver.domain.analysis.dto.response.AnalysisResponse;
import kr.hs.dgsw.itdaserver.domain.analysis.entity.UserAnalysis;
import kr.hs.dgsw.itdaserver.domain.analysis.port.AnalysisService;
import kr.hs.dgsw.itdaserver.domain.analysis.repository.UserAnalysisRepository;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnalysisServiceImpl implements AnalysisService {

    private final UserAnalysisRepository userAnalysisRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AnalysisResponse save(SaveAnalysisRequest request) {
        Long userId = request.userId();
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("사용자를 찾을 수 없습니다.");
        }

        UserAnalysis analysis = userAnalysisRepository.findById(userId)
                .map(saved -> {
                    saved.overwrite(request.content());
                    return saved;
                })
                .orElseGet(() -> userAnalysisRepository.save(new UserAnalysis(userId, request.content())));

        return AnalysisResponse.from(analysis);
    }

    @Override
    @Transactional(readOnly = true)
    public AnalysisResponse findByUserId(Long userId) {
        return userAnalysisRepository.findById(userId)
                .map(AnalysisResponse::from)
                .orElseThrow(() -> new NotFoundException("저장된 분석 결과가 없습니다."));
    }
}
