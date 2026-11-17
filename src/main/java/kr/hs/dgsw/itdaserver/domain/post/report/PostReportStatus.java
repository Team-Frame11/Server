package kr.hs.dgsw.itdaserver.domain.post.report;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PostReportStatus {
    RECEIVED,
    RESOLVED,
    REJECTED;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static PostReportStatus fromJson(String value) {
        return valueOf(value);
    }
}
