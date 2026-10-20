package kr.hs.dgsw.itdaserver.domain.crud.port;

import kr.hs.dgsw.itdaserver.domain.crud.dto.response.ReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.response.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.crud.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;


public interface ReportService {

    Report makeReport(User user, ReportRequest request, String imageUrl);

    ReportPageResponse searchReports(ReportResponse condition);

    void deleteReport(Long userId, Long reportId);
}
