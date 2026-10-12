package kr.hs.dgsw.itdaserver.domain.crud.controller;


import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.crud.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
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
    public ResponseEntity<Report> viewReports(@PathVariable Long id){
        Report report = reportRepository.findById(id).orElseThrow();

        return ResponseEntity.ok().body(report);
    }

    @PostMapping
    public ResponseEntity<Report> makeReport(@AuthenticationPrincipal Long userId,
                                             @RequestBody ReportRequest request){
        User user = userRepository.findById(userId).orElseThrow();
        Report report = reportService.makeReport(user, request);

        return ResponseEntity.status(201).body(report);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id){
        reportRepository.deleteById(id);

        return ResponseEntity.ok().build();
    }
}
