package kr.hs.dgsw.itdaserver.domain.animal.search.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchRequest {

    private String breed;
    private String gender;
    private Boolean neutering;
    private Integer minAge;
    private Integer maxAge;
    private Double minWeight;
    private Double maxWeight;
    private String organ;
    private String center;
    private String state;
}
