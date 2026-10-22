package kr.hs.dgsw.itdaserver.domain.post.service;


import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportItemResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.post.dto.request.ReportRequest;
import kr.hs.dgsw.itdaserver.domain.post.port.ReportService;
import kr.hs.dgsw.itdaserver.domain.post.entity.Report;
import kr.hs.dgsw.itdaserver.domain.post.repository.ReportRepository;
import kr.hs.dgsw.itdaserver.domain.post.repository.ReportSpecification;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.entity.UserRole;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.domain.comment.repository.ReportCommentRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import kr.hs.dgsw.itdaserver.global.s3.ImageStorage;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.AccessDeniedException;
import java.util.Objects;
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
    private final ReportCommentRepository reportCommentRepository;
    private final UserRepository userRepository;
    private final ImageStorage imageStorage;

    @Override
    public Report makeReport(User user, ReportRequest request, String imageUrl){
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
                imageUrl(imageUrl).
                user(user).
                build();
        reportRepository.save(report);
        return report;
    }

    @Override
    @Transactional
    public Report updateReport(Long userId, Long reportId, ReportRequest request, MultipartFile image){
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));
        if (report.getUser() == null || !Objects.equals(report.getUser().getId(), userId)) {
            throw new AccessDeniedException("본인이 작성한 글만 수정할 수 있습니다.");
        }
        String oldImageUrl = report.getImageUrl();
        String imageUrl = (image == null || image.isEmpty()) ? oldImageUrl : imageStorage.save(image);
        report.update(request, imageUrl);
        if (!Objects.equals(oldImageUrl, imageUrl)) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit(){
                    imageStorage.delete(report.getImageUrl());
                }
            });
        }
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportPageResponse searchReports(ReportResponse condition) {
        Sort.Direction direction = "asc".equalsIgnoreCase(condition.dateOrder())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        int page = Math.max(condition.page() - 1, 0);
        int size = condition.size() > 0 ? Math.min(condition.size(), 100) : 10;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "date"));

        Page<ReportItemResponse> result = reportRepository
                .findAll(ReportSpecification.search(condition), pageable)
                .map(ReportItemResponse::from);

        return ReportPageResponse.from(result);
    }

    @Override
    @Transactional
    public void deleteReport(Long userId, Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new NotFoundException("게시글을 찾을 수 없습니다."));
        User requester = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        boolean isOwner = report.getUser() != null && Objects.equals(report.getUser().getId(), userId);
        boolean isAdmin = requester.getRole() == UserRole.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("본인이 작성한 글만 삭제할 수 있습니다.");
        }
        reportCommentRepository.deleteByReport(report);
        reportRepository.delete(report);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit(){
                imageStorage.delete(report.getImageUrl());
            }
        });
    }
}
