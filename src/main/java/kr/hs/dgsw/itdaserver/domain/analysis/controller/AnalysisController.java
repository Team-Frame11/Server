package kr.hs.dgsw.itdaserver.domain.analysis.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.domain.analysis.dto.request.SaveAnalysisRequest;
import kr.hs.dgsw.itdaserver.domain.analysis.dto.response.AnalysisResponse;
import kr.hs.dgsw.itdaserver.domain.analysis.port.AnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "08. AI 분석 결과 API", description = "AI 분석 결과 저장(덮어쓰기) 및 사용자별 조회 API")
@RestController
@RequestMapping("/api/analyses")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @Operation(summary = "AI 분석 결과 저장", description = "같은 userId로 다시 보내면 기존 결과를 덮어씁니다.")
    @PostMapping
    public ResponseEntity<AnalysisResponse> save(@Valid @RequestBody SaveAnalysisRequest request) {
        return ResponseEntity.ok(analysisService.save(request));
    }

    @Operation(summary = "AI 분석 결과 조회")
    @GetMapping("/{userId}")
    public ResponseEntity<AnalysisResponse> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(analysisService.findByUserId(userId));
    }
}
