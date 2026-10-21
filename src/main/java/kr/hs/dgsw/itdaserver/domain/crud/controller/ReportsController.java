package kr.hs.dgsw.itdaserver.domain.crud.controller;


import kr.hs.dgsw.itdaserver.domain.crud.dto.response.ReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.response.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.crud.dto.response.ReportItemResponse;
import kr.hs.dgsw.itdaserver.domain.crud.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import jakarta.validation.Validator;
import kr.hs.dgsw.itdaserver.domain.s3ImageStorage.ImageStorage;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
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
    private final ImageStorage imageStorage;
    private final JsonMapper jsonMapper;
    private final Validator validator;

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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportItemResponse> makeReport(@AuthenticationPrincipal Long userId,
                                             @RequestPart("post") String post,
                                             @RequestPart(value = "image", required = false) MultipartFile image){
        ReportRequest request = parseReportRequest(post);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        String imageUrl = imageStorage.save(image);
        Report report = reportService.makeReport(user, request, imageUrl);

        return ResponseEntity.status(201).body(ReportItemResponse.from(report));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ReportItemResponse> updateReport(@AuthenticationPrincipal Long userId,
                                                           @RequestPart("post") String post,
                                                           @RequestPart(value = "image", required = false) MultipartFile image,
                                                           @PathVariable Long id){
        ReportRequest request = parseReportRequest(post);
        Report report = reportService.updateReport(userId, id, request, image);
        return ResponseEntity.ok(ReportItemResponse.from(report));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@AuthenticationPrincipal Long userId, @PathVariable Long id){
        reportService.deleteReport(userId, id);

        return ResponseEntity.ok().build();
    }

    private ReportRequest parseReportRequest(String post) {
        ReportRequest request;
        try {
            request = jsonMapper.readValue(post, ReportRequest.class);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("게시글 형식이 올바르지 않습니다.", e);
        }
        if (request == null || !validator.validate(request).isEmpty()) {
            throw new IllegalArgumentException("게시글 값을 확인해 주세요.");
        }
        return request;
    }
}
