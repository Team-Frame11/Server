package kr.hs.dgsw.itdaserver.domain.crud.service;


import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ReportItemResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.reponse.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.crud.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportSpecification;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportInfo implements ReportService {

    private final ReportRepository reportRepository;

    @Override
    public Report makeReport(User user, ReportRequest request){
        Report report = Report.builder().
                breed(request.breed()).
                gender(request.gender()).
                age(request.age()).
                weight(request.weight()).
                color(request.color()).
                comment(request.comment()).
                location(request.location()).
                contact(request.contact()).
                content(request.content()).
                type(request.type()).
                user(user).
                build();
        reportRepository.save(report);
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportPageResponse searchReports(ReportResponse condition) {
        Sort.Direction direction = "asc".equalsIgnoreCase(condition.dateOrder())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        int page = Math.max(condition.page(), 0);
        int size = condition.size() > 0 ? Math.min(condition.size(), 100) : 10;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "date"));

        Page<ReportItemResponse> result = reportRepository
                .findAll(ReportSpecification.search(condition), pageable)
                .map(ReportItemResponse::from);

        return ReportPageResponse.from(result);
    }
}
