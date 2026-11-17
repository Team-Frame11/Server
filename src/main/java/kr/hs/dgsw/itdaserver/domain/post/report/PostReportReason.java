package kr.hs.dgsw.itdaserver.domain.post.report;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PostReportReason {
    FALSE_INFORMATION,
    SPAM,
    INAPPROPRIATE_CONTENT,
    PERSONAL_INFORMATION,
    OTHER;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static PostReportReason fromJson(String value) {
        return valueOf(value);
    }
}
