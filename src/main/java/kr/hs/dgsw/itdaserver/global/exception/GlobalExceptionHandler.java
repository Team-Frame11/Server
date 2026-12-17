package kr.hs.dgsw.itdaserver.global.exception;

import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateEmailException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.DuplicateUsernameException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidCredentialsException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.InvalidTokenException;
import kr.hs.dgsw.itdaserver.domain.auth.exception.PasswordResetUnavailableException;
import kr.hs.dgsw.itdaserver.domain.auth.dto.response.MessageResponse;
import kr.hs.dgsw.itdaserver.domain.user.exception.SurveyRetakeUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.ResponseEntity;
import kr.hs.dgsw.itdaserver.domain.post.report.PostReportConflictException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(org.springframework.web.multipart.support.MissingServletRequestPartException.class)
    public ResponseEntity<MessageResponse> handleMissingPart(Exception exception) {
        return ResponseEntity.badRequest().body(new MessageResponse("필수 파일 또는 요청 항목이 없습니다."));
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<MessageResponse> handleLargeUpload(Exception exception) {
        return ResponseEntity.status(413).body(new MessageResponse("업로드 가능한 파일 크기를 초과했습니다."));
    }

    @ExceptionHandler(PasswordResetUnavailableException.class)
    public ResponseEntity<MessageResponse> handlePasswordResetUnavailable(PasswordResetUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new MessageResponse(exception.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<MessageResponse> handleNotFound(NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse(exception.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<MessageResponse> handleForbidden(AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("접근 권한이 없습니다."));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HandlerMethodValidationException.class,
            HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<MessageResponse> handleBadRequest(Exception exception) {
        return ResponseEntity.badRequest().body(new MessageResponse("요청 값을 확인해 주세요."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<MessageResponse> handleIllegalArgument(IllegalArgumentException exception) {
        String message = exception.getMessage() != null ? exception.getMessage() : "요청 값을 확인해 주세요.";
        return ResponseEntity.badRequest().body(new MessageResponse(message));
    }

    @ExceptionHandler({PostReportConflictException.class, SurveyRetakeUnavailableException.class})
    public ResponseEntity<MessageResponse> handleStateConflict(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<MessageResponse> handleConflict(Exception exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new MessageResponse("중복되거나 현재 상태와 충돌하는 요청입니다."));
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<MessageResponse> handleDuplicateEmail(
            DuplicateEmailException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(exception.getMessage()));
    }

    @ExceptionHandler(DuplicateUsernameException.class)
    public ResponseEntity<MessageResponse> handleDuplicateUsername(
            DuplicateUsernameException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(exception.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<MessageResponse> handleInvalidCredentials(
            InvalidCredentialsException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse(exception.getMessage()));
    }

    @ExceptionHandler(InvalidTokenException.class)
    ResponseEntity<MessageResponse> handleInvalidToken(
            InvalidTokenException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse(exception.getMessage()));
    }
}
