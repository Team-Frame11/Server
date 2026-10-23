package kr.hs.dgsw.itdaserver.domain.animal.match.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchRequest {

    @NotBlank
    private String breed;
    @NotBlank
    private String gender;
    @NotNull
    private Integer minAge;
    @NotNull
    private Integer maxAge;
    @NotNull
    private Double minWeight;
    @NotNull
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