package kr.hs.dgsw.itdaserver.domain.search.dto.request;

import kr.hs.dgsw.itdaserver.domain.match.entity.Match;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchRequest {

    private String breed;
    private String gender;
    private Integer minAge;
    private Integer maxAge;
    private Double minWeight;
    private Double maxWeight;

    private String status;
    private String type;
    private Boolean neutering;
    private String color;
    private String organ;
    private String location;
    private String center;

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
