package kr.hs.dgsw.itdaserver.domain.post.controller;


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
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class ReportsController {

    private final ReportService reportService;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ReportPageResponse> searchReports(@ModelAttribute ReportResponse reportResponse){
        return ResponseEntity.ok(reportService.searchReports(reportResponse));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReportItemResponse> viewReports(@PathVariable Long id){
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));

        return ResponseEntity.ok().body(ReportItemResponse.from(report));
    }

    @PostMapping
    public ResponseEntity<ReportItemResponse> makeReport(@AuthenticationPrincipal Long userId,
                                             @Valid @RequestBody ReportRequest request){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        Report report = reportService.makeReport(user, request);

        return ResponseEntity.status(201).body(ReportItemResponse.from(report));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@AuthenticationPrincipal Long userId, @PathVariable Long id){
        reportService.deleteReport(userId, id);

        return ResponseEntity.ok().build();
    }
}
