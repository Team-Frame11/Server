package kr.hs.dgsw.itdaserver.domain.post.port;

import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;


public interface ReportService {

    Report makeReport(User user, ReportRequest request);

    ReportPageResponse searchReports(ReportResponse condition);

    void deleteReport(Long userId, Long reportId);
}
