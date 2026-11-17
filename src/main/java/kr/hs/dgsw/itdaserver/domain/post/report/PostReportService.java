package kr.hs.dgsw.itdaserver.domain.post.report;

import kr.hs.dgsw.itdaserver.domain.post.dto.response.PostItemResponse;
import kr.hs.dgsw.itdaserver.domain.post.entity.Post;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.CreatePostReportRequest;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.PostReportDetailResponse;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.PostReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.PostReportReceipt;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.ProcessPostReportRequest;
import kr.hs.dgsw.itdaserver.domain.post.repository.PostRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostReportService {

    private final PostRepository postRepository;
    private final PostReportRepository reportRepository;

    @Transactional
    public PostReportReceipt create(Long postId, Long reporterId, CreatePostReportRequest request) {
        Post post = postRepository.findByIdForReport(postId)
                .filter(candidate -> "실종".equals(candidate.getType()) || "발견".equals(candidate.getType()))
                .orElseThrow(() -> new NotFoundException("신고할 수 있는 게시물을 찾을 수 없습니다."));
        String details = trimToNull(request.details());
        if (request.reason() == PostReportReason.OTHER && details == null) {
            throw new IllegalArgumentException("기타 사유의 상세 설명을 입력해 주세요.");
        }
        if (reportRepository.existsByReporterIdAndPostId(reporterId, postId)) {
            throw new PostReportConflictException("이미 신고한 게시물입니다.");
        }
        PostReport report = reportRepository.save(new PostReport(post, reporterId, request.reason(), details));
        return new PostReportReceipt(report.getId(), report.getPostId(), report.getStatus());
    }

    @Transactional(readOnly = true)
    public PostReportPageResponse list(PostReportStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<PostReport> reports = status == null
                ? reportRepository.findAll(pageable)
                : reportRepository.findByStatus(status, pageable);
        var items = reports.map(report -> new PostReportPageResponse.Item(
                report.getId(), report.getPostId(), report.getReason(), report.getStatus(), report.getCreatedAt()
        )).getContent();
        return new PostReportPageResponse(items, reports.getNumber(), reports.getSize(),
                reports.getTotalElements(), reports.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PostReportDetailResponse detail(Long id) {
        return toDetail(reportRepository.findWithPostById(id)
                .orElseThrow(() -> new NotFoundException("신고를 찾을 수 없습니다.")));
    }

    @Transactional
    public PostReportDetailResponse process(Long id, Long adminId, ProcessPostReportRequest request) {
        PostReport report = reportRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("신고를 찾을 수 없습니다."));
        report.process(request.status(), adminId, trimToNull(request.adminNote()));
        return toDetail(report);
    }

    private PostReportDetailResponse toDetail(PostReport report) {
        return new PostReportDetailResponse(
                report.getId(), report.getPostId(), report.getReporterId(), report.getReason(),
                report.getDetails(), report.getStatus(), report.getCreatedAt(), report.getProcessedByUserId(),
                report.getProcessedAt(), report.getAdminNote(),
                report.getPost() == null ? null : PostItemResponse.from(report.getPost())
        );
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
