package kr.hs.dgsw.itdaserver.domain.crud.service;


import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.crud.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.report.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
}
