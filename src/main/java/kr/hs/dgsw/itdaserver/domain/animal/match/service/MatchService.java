package kr.hs.dgsw.itdaserver.domain.animal.match.service;

import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import kr.hs.dgsw.itdaserver.domain.animal.repository.query.AnimalQueryRepository;
import kr.hs.dgsw.itdaserver.domain.animal.match.dto.request.MatchRequest;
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

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final AnimalQueryRepository animalQueryRepository;

    @Transactional
    public void saveMatchData(Long userId, MatchRequest request) {

        if (!request.isValid()) {
            throw new IllegalArgumentException("필수 매칭 조건 데이터가 누락되었습니다.");
        }

        Optional<Match> existingMatch = matchRepository.findByUserId(userId);

        if (existingMatch.isPresent()) {
            Match match = existingMatch.get();
            match.update(
                    request.getBreed(), request.getGender(),
                    request.getMinAge(), request.getMaxAge(),
                    request.getMinWeight(), request.getMaxWeight()
            );
        } else {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new NotFoundException("존재하지 않는 유저입니다."));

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