package kr.hs.dgsw.itdaserver.domain.post.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportItemResponse;
import kr.hs.dgsw.itdaserver.domain.post.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import jakarta.validation.Valid;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "02. 제보/게시판 API", description = "게시글(제보/입양 등) CRUD API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class ReportsController {

    private final ReportService reportService;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    @Operation(summary = "게시글 목록 조회 및 검색", description = "조건에 맞는 게시글 목록을 검색하고 페이징하여 반환합니다.")
    @GetMapping
    public ResponseEntity<ReportPageResponse> searchReports(@ParameterObject @ModelAttribute ReportResponse reportResponse){
        return ResponseEntity.ok(reportService.searchReports(reportResponse));
    }

    @Operation(summary = "게시글 상세 조회", description = "특정 게시글의 상세 정보를 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<ReportItemResponse> viewReports(@PathVariable Long id){
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));

        return ResponseEntity.ok().body(ReportItemResponse.from(report));
    }

    @Operation(summary = "게시글 작성", description = "새로운 게시글을 작성합니다.")
    @PostMapping
    public ResponseEntity<ReportItemResponse> makeReport(@AuthenticationPrincipal Long userId,
                                                         @Valid @RequestBody ReportRequest request){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        Report report = reportService.makeReport(user, request);

        return ResponseEntity.status(201).body(ReportItemResponse.from(report));
    }

    @Operation(summary = "게시글 삭제", description = "본인이 작성한 게시글을 삭제합니다.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@AuthenticationPrincipal Long userId, @PathVariable Long id){
        reportService.deleteReport(userId, id);
        return ResponseEntity.ok().build();
    }
}