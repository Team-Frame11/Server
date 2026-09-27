package kr.hs.dgsw.itdaserver.domain.crud.controller;


import jakarta.transaction.Transactional;
import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;
import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.crud.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/report")
public class ReportsController {

    private final ReportRepository reportRepository;
    private final ReportService reportService;
    private final UserRepository userRepository;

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
    public ResponseEntity<Report> makeReport(@AuthenticationPrincipal Long userId, @RequestBody ReportRequest request){
        User user = userRepository.findById(userId).orElseThrow();
        Report report =  reportService.makeReport(user, request);

        return ResponseEntity.status(201).body(report);
    }


    @Transactional
    @PutMapping("/update/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable Long id , @RequestBody ReportRequest request,
                                               @AuthenticationPrincipal Long userId){
        if(checkReal(userId, id)){
            Report report = reportRepository.findById(id).orElseThrow();
            Report updateReport = report.update(request);
            return ResponseEntity.ok().body(updateReport);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @Transactional
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id,
                                             @AuthenticationPrincipal Long userId){

        if(checkReal(userId, id)){
            reportRepository.deleteById(id);

            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }


    @GetMapping("/view/{id}")
    public ResponseEntity<Report> viewReport(@PathVariable Long id){
        Report report = reportRepository.findById(id).orElseThrow();

        return ResponseEntity.ok().body(report);
    }

    @GetMapping("/viewAll")
    public ResponseEntity<List<Report>> viewAllMyReport(@AuthenticationPrincipal Long userId){
        User user = userRepository.findById(userId).orElseThrow();
        List<Report> reports = reportRepository.findByUser(user);

        return ResponseEntity.ok().body(reports);
    }

    public Boolean checkReal(Long userId, Long reportId) {
        Report report = reportRepository.findById(reportId).orElseThrow();

        return report.getUser().getId().equals(userId);
    }
}
