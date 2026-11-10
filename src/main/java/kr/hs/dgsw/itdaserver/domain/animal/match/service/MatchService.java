package kr.hs.dgsw.itdaserver.domain.animal.match.service;

import kr.hs.dgsw.itdaserver.domain.animal.match.dto.request.MatchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.match.entity.Match;
import kr.hs.dgsw.itdaserver.domain.animal.match.repository.MatchRepository;
import kr.hs.dgsw.itdaserver.domain.animal.repository.query.AnimalQueryRepository;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.validation.SearchRangeValidator;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final AnimalQueryRepository animalQueryRepository;
    private final UserRepository userRepository;

    @Transactional
    public void saveMatchData(Long userId, MatchRequest request) {
        SearchRangeValidator.validate(request.getMinAge(), request.getMaxAge(),
                request.getMinWeight(), request.getMaxWeight());
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new NotFoundException("유저를 찾을 수 없습니다. ID: " + userId));
        Optional<Match> existingMatch = matchRepository.findByUserId(userId);

        if (existingMatch.isPresent()) {
            Match match = existingMatch.get();
            match.update(
                    request.getBreed(),
                    request.getGender(),
                    request.getMinAge(),
                    request.getMaxAge(),
                    request.getMinWeight(),
                    request.getMaxWeight()
            );
        } else {
            Match newMatch = Match.builder()
                    .user(user)
                    .breed(request.getBreed())
                    .gender(request.getGender())
                    .minAge(request.getMinAge())
                    .maxAge(request.getMaxAge())
                    .minWeight(request.getMinWeight())
                    .maxWeight(request.getMaxWeight())
                    .build();
            matchRepository.save(newMatch);
        }
        // 추천 결과와 검사 완료 상태는 같은 트랜잭션에서 함께 저장한다.
        user.completeSurvey();
    }

    @Transactional(readOnly = true)
    public Page<SearchResponse> getMatchResult(Long userId, Pageable pageable) {
        Match match = matchRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("매칭 결과가 존재하지 않습니다."));

        SearchRequest searchRequest = SearchRequest.from(match);

        Page<SearchResponse> animals = animalQueryRepository.findMatchingAnimals(searchRequest, pageable);

        if (animals.getTotalElements() == 0 && StringUtils.hasText(searchRequest.getBreed())) {
            log.info("유저 ID {}의 정밀 매칭 결과 0건 -> 체급 기반 폴백 검색 실행", userId);
            return animalQueryRepository.findFallbackAnimals(searchRequest, pageable);
        }

        return animals;
    }
}
