package kr.hs.dgsw.itdaserver.domain.match.dto.response;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MatchResponse {

    private Long animalId;
    private String breed;
    private String photoUrl;
    private String gender;
    private Integer age;

    public static MatchResponse of(Animal animal) {
        return MatchResponse.builder()
                .animalId(animal.getId())
                .breed(animal.getBreed())
                .photoUrl(animal.getPhotoUrl())
                .gender(animal.getGender())
                .age(animal.getAge())
                .build();
    }
}