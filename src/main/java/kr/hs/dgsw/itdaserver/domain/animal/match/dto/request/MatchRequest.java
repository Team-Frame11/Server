package kr.hs.dgsw.itdaserver.domain.animal.match.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchRequest {

    private String breed;
    private String gender;
    private Integer minAge;
    private Integer maxAge;
    private Double minWeight;
    private Double maxWeight;

    public boolean isValid() {
        return breed != null && !breed.isBlank()
                && gender != null && !gender.isBlank()
                && minAge != null
                && maxAge != null
                && minWeight != null
                && maxWeight != null;
    }
}