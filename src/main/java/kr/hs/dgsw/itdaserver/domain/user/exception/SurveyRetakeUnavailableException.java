package kr.hs.dgsw.itdaserver.domain.user.exception;

public class SurveyRetakeUnavailableException extends RuntimeException {

    public SurveyRetakeUnavailableException() {
        super("검사 완료 후 30일이 지나야 재검사할 수 있습니다.");
    }
}
