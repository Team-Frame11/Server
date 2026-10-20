package kr.hs.dgsw.itdaserver.domain.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException() {
        super("유효하지 않는 토큰입니다");
    }
}
