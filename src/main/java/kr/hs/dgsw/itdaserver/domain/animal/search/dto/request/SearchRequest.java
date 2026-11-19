package kr.hs.dgsw.itdaserver.domain.animal.search.dto.request;

import lombok.*;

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
}
