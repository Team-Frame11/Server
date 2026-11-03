package kr.hs.dgsw.itdaserver.domain.auth.exception;

public class PasswordResetUnavailableException extends RuntimeException {
    public PasswordResetUnavailableException() {
        super("비밀번호 재설정 메일 서비스가 준비되지 않았습니다.");
    }
}
