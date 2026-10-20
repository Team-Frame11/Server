package kr.hs.dgsw.itdaserver.domain.auth.exception;

public class DuplicateUsernameException extends RuntimeException {
    public DuplicateUsernameException() {
        super("이미 사용중인 아이디 입니다");
    }
}
