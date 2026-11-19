package kr.hs.dgsw.itdaserver.domain.animal.search.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SearchResponse {

    private Long animalId;
    private String photoUrl;
    private String type;
    private String breed;
    private String gender;
    private String age;
    private Double weight;
    private String state;
    private String location;
    private String center;
    private String noticeNumber;
    private Boolean hide;

    public SearchResponse(Long animalId, String photoUrl, String type, String breed, String gender,
                          String age, Float weight, String state, String location, String center,
                          String noticeNumber, Boolean hide) {
        this.animalId = animalId;
        this.photoUrl = photoUrl;
        this.type = type;
        this.breed = breed;
        this.gender = gender;
        this.age = age;
        this.weight = weight == null ? null : weight.doubleValue();
        this.state = state;
        this.location = location;
        this.center = center;
        this.noticeNumber = noticeNumber;
        this.hide = hide;
    }

    public String getStatus() {
        return state;
    }

    public String getName() {
        if (breed == null || !breed.startsWith("[")) return breed;
        int prefixEnd = breed.indexOf(']');
        return prefixEnd < 0 ? breed : breed.substring(prefixEnd + 1).stripLeading();
    }
}
