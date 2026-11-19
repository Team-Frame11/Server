package kr.hs.dgsw.itdaserver.domain.post.report;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MessageResponse;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.CreatePostReportRequest;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.PostReportDetailResponse;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.PostReportPageResponse;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.PostReportReceipt;
import kr.hs.dgsw.itdaserver.domain.post.report.dto.ProcessPostReportRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "08. 게시물 신고", description = "실종·발견 제보 글 신고와 관리자 처리")
@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@ApiResponse(responseCode = "401", description = "로그인이 필요하거나 토큰이 유효하지 않음",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                examples = @ExampleObject(value = "{\"message\":\"인증이 필요합니다.\"}")))
@ApiResponse(responseCode = "400", description = "요청 값이 유효하지 않음",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                examples = @ExampleObject(value = "{\"message\":\"요청 값을 확인해 주세요.\"}")))
public class PostReportController {

    private final PostReportService service;

    @Operation(summary = "게시물 신고 접수", description = "기타 사유를 선택하면 상세 설명이 필요합니다.")
    @ApiResponse(responseCode = "201", description = "신고 접수 완료", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "신고할 수 있는 게시물을 찾을 수 없음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"신고할 수 있는 게시물을 찾을 수 없습니다.\"}")))
    @ApiResponse(responseCode = "409", description = "같은 게시물을 이미 신고함",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"이미 신고한 게시물입니다.\"}")))
    @PostMapping("/posts/{postId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public PostReportReceipt create(@PathVariable @Positive Long postId, @AuthenticationPrincipal Long userId,
                                    @Valid @RequestBody CreatePostReportRequest request) {
        return service.create(postId, userId, request);
    }

    @Operation(summary = "관리자 신고 목록 조회",
            description = "상태 생략 시 전체 신고를 조회합니다. 최신 접수순으로 정렬되며 요청 페이지는 1부터 시작합니다.")
    @ApiResponse(responseCode = "200", description = "신고 목록", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "403", description = "관리자 권한 필요",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"접근 권한이 없습니다.\"}")))
    @GetMapping("/admin/post-reports")
    public ResponseEntity<PostReportPageResponse> list(
            @RequestParam(required = false) PostReportStatus status,
            @RequestParam(defaultValue = "1") @Positive int page,
            @RequestParam(defaultValue = "20") @Positive @Max(100) int size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.list(status, page, size));
    }

    @Operation(summary = "관리자 신고 상세 조회", description = "대상 게시물이 삭제된 경우 post 필드는 null입니다.")
    @ApiResponse(responseCode = "200", description = "신고 상세", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "403", description = "관리자 권한 필요",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"접근 권한이 없습니다.\"}")))
    @ApiResponse(responseCode = "404", description = "신고를 찾을 수 없음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"신고를 찾을 수 없습니다.\"}")))
    @GetMapping("/admin/post-reports/{reportId}")
    public ResponseEntity<PostReportDetailResponse> detail(@PathVariable @Positive Long reportId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.detail(reportId));
    }

    @Operation(summary = "관리자 신고 처리",
            description = "접수 상태의 신고를 처리 완료 또는 기각으로 변경하고 처리자와 처리 시각을 기록합니다.")
    @ApiResponse(responseCode = "200", description = "갱신된 신고 상세", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "403", description = "관리자 권한 필요",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"접근 권한이 없습니다.\"}")))
    @ApiResponse(responseCode = "404", description = "신고를 찾을 수 없음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"신고를 찾을 수 없습니다.\"}")))
    @ApiResponse(responseCode = "409", description = "이미 처리된 신고",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class),
                    examples = @ExampleObject(value = "{\"message\":\"이미 처리된 신고입니다.\"}")))
    @PatchMapping("/admin/post-reports/{reportId}")
    public ResponseEntity<PostReportDetailResponse> process(@PathVariable @Positive Long reportId,
                                                            @AuthenticationPrincipal Long userId,
                                                            @Valid @RequestBody ProcessPostReportRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.process(reportId, userId, request));
    }
}
