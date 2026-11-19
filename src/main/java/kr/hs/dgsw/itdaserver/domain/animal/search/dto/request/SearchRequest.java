package kr.hs.dgsw.itdaserver.domain.animal.search.dto.request;

import lombok.*;
import org.springframework.util.StringUtils;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchRequest {

    private String breed;
    private String type;
    private String gender;
    private String organ;
    private String center;
    private String state;
    private String status;

    public String getState() {
        boolean hasState = StringUtils.hasText(state);
        boolean hasStatus = StringUtils.hasText(status);
        if (hasState && hasStatus && !state.trim().equals(status.trim())) {
            throw new IllegalArgumentException("state와 status에는 같은 상태를 입력해 주세요.");
        }
        return hasState ? state.trim() : hasStatus ? status.trim() : null;
    }
}
