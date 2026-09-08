package kr.hs.dgsw.itdaserver.domain.match.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MatchRequest {

    private String livingSpace;
    private Boolean hasChild;
    private Integer petCount;
    private Boolean hasAllergy;
}
