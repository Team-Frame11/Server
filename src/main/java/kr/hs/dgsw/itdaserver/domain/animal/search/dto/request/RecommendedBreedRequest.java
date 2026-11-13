package kr.hs.dgsw.itdaserver.domain.animal.search.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class RecommendedBreedRequest {
    @NotBlank
    @Size(max = 255)
    private String breed;
}
