package kr.hs.dgsw.itdaserver.domain.animal.match.service;

import kr.hs.dgsw.itdaserver.global.exception.ExternalApiException;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import kr.hs.dgsw.itdaserver.domain.animal.repository.query.AnimalQueryRepository;
import kr.hs.dgsw.itdaserver.domain.animal.match.dto.request.MatchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.match.dto.response.MatchResponse;
import kr.hs.dgsw.itdaserver.domain.animal.match.entity.Match;
import kr.hs.dgsw.itdaserver.domain.animal.match.repository.MatchRepository;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final AnimalQueryRepository animalQueryRepository;
    private final TransactionTemplate transactionTemplate;
    private final RestClient aiRestClient;

    public void saveMatchData(Long userId, MatchRequest request) {

        MatchResponse matchResponse;
        try {
            matchResponse = aiRestClient.post()
                    .uri("/api/v1/breeds/recommend")
                    .body(request)
                    .retrieve()
                    .body(MatchResponse.class);
        } catch (RestClientException e) {
            throw new ExternalApiException("AI 서버에 연결하지 못했습니다.", e);
        }

        if (matchResponse == null || !matchResponse.isValid()) {
            throw new ExternalApiException("AI 추천 응답 데이터가 비정상적이거나 필수 값이 누락되었습니다.");
        }

        transactionTemplate.executeWithoutResult(status -> {
            Optional<Match> existingMatch = matchRepository.findByUserId(userId);

            if (existingMatch.isPresent()) {
                Match match = existingMatch.get();
                match.update(
                        matchResponse.getBreed(), matchResponse.getGender(),
                        matchResponse.getMinAge(), matchResponse.getMaxAge(),
                        matchResponse.getMinWeight(), matchResponse.getMaxWeight()
                );
            } else {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new NotFoundException("존재하지 않는 유저입니다."));

                Match newMatch = Match.builder()
                        .user(user)
                        .breed(matchResponse.getBreed())
                        .gender(matchResponse.getGender())
                        .minAge(matchResponse.getMinAge())
                        .maxAge(matchResponse.getMaxAge())
                        .minWeight(matchResponse.getMinWeight())
                        .maxWeight(matchResponse.getMaxWeight())
                        .build();

                matchRepository.save(newMatch);
            }
        });
    }

    @Transactional(readOnly = true)
    public Page<SearchResponse> getMatchResult(Long userId, Pageable pageable) {
        Match match = matchRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("인터뷰 결과가 존재하지 않습니다."));

        SearchRequest searchRequest = SearchRequest.from(match);

        return animalQueryRepository
                .findMatchingAnimals(searchRequest, pageable)
                .map(SearchResponse::of);
    }
}
