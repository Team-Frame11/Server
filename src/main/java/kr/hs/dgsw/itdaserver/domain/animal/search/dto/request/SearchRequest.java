package kr.hs.dgsw.itdaserver.domain.animal.search.dto.request;

import kr.hs.dgsw.itdaserver.domain.animal.match.entity.Match;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class SearchRequest {

    private String breed;
    private String gender;
    private Integer minAge;
    private Integer maxAge;
    private Double minWeight;
    private Double maxWeight;
    private String organ;
    private String center;
    private String state;

    public static SearchRequest from(Match match) {
        return SearchRequest.builder()
                .breed(match.getBreed())
                .gender(match.getGender())
                .minAge(match.getMinAge())
                .maxAge(match.getMaxAge())
                .minWeight(match.getMinWeight())
                .maxWeight(match.getMaxWeight())
                .build();
    }
}
