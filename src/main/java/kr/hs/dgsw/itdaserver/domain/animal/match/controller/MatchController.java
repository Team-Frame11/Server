package kr.hs.dgsw.itdaserver.domain.animal.match.controller;

import kr.hs.dgsw.itdaserver.domain.animal.match.dto.request.MatchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.match.service.MatchService;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @PostMapping("/{userId}")
    public ResponseEntity<String> saveMatchResult(
            @PathVariable Long userId,
            @RequestBody MatchRequest request
    ) {
        log.info("유저 ID {}의 AI 매칭 결과 저장 요청", userId);
        matchService.saveMatchData(userId, request);

        return ResponseEntity.ok("AI 인터뷰 결과가 성공적으로 저장되었습니다.");
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Page<SearchResponse>> getMatchResult(
            @PathVariable Long userId,
            @PageableDefault(size = 30, page = 0) Pageable pageable
    ) {
        log.info("유저 ID {}의 AI 매칭 검색 요청: 페이지={}", userId, pageable.getPageNumber());

        Page<SearchResponse> result = matchService.getMatchResult(userId, pageable);

        return ResponseEntity.ok(result);
    }
}