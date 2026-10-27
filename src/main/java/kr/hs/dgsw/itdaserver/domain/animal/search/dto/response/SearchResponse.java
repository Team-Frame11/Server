package kr.hs.dgsw.itdaserver.domain.animal.search.dto.response;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SearchResponse {

    private Long animalId;
    private String breed;
    private String photoUrl;
    private String gender;
    private String age;
    private Float weight;

    public static SearchResponse of(Animal animal) {
        return SearchResponse.builder()
                .animalId(animal.getId())
                .breed(animal.getBreed())
                .photoUrl(animal.getPhotourl())
                .gender(animal.getGender())
                .age(animal.getAge())
                .weight(animal.getWeight())
                .build();
    }
}