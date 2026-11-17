package kr.hs.dgsw.itdaserver.domain.animal.search.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SearchResponse {

    private Long animalId;
    private String breed;
    private String photoUrl;
    private String gender;
    private String age;
    private Float weight;
    private String type;
    private String state;
    private String location;
    private String center;
    private String noticeNumber;
}
