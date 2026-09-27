package kr.hs.dgsw.itdaserver.domain.crud.controller;


import jakarta.transaction.Transactional;
import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.crud.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/report")
public class ReportsController {

    private final ReportRepository reportRepository;
    private final ReportService reportService;

    @GetMapping("/all")
    public ResponseEntity<List<ReportResponse>> findAllReport(){
        List<Report> reports = reportRepository.findAll();
        List<ReportResponse> reportResponses = new ArrayList<>();

        for(Report report : reports){
            ReportResponse response = ReportResponse.from(report);
            reportResponses.add(response);
        }

        return ResponseEntity.ok().body(reportResponses);
    }

    @PostMapping("/make")
    public ResponseEntity<Report> makeReport(@AuthenticationPrincipal User user, @RequestBody ReportRequest request){
        Report report =  reportService.makeReport(user, request);

        return ResponseEntity.status(201).body(report);
    }


    @Transactional
    @PutMapping("/update/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable Long id , @RequestBody ReportRequest request){
        Report report = reportRepository.findById(id).orElseThrow();

        Report updateReport = report.update(request);

        return ResponseEntity.ok().body(updateReport);
    }

    @Transactional
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id){
        reportRepository.deleteById(id);

        return ResponseEntity.ok().build();
    }


    @GetMapping("/view/{id}")
    public ResponseEntity<Report> viewReport(@PathVariable Long id){
        Report report = reportRepository.findById(id).orElseThrow();

        return ResponseEntity.ok().body(report);
    }

    @GetMapping("/viewAll")
    public ResponseEntity<List<Report>> viewAllMyReport(@AuthenticationPrincipal User user){
        List<Report> reports = reportRepository.findByUser(user);

        return ResponseEntity.ok().body(reports);
    }
}
