package kr.hs.dgsw.itdaserver.domain.animal.search.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ShelterResponse {

    private final String shelterName;
    private final String address;
    private final String shelterNumber;
}
