package kr.hs.dgsw.itdaserver.domain.animal.search.dto.response;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Health;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AnimalDetailResponse {

    private static final String NOT_VACCINATED = "미접종";

    private Long animalId;
    private String state;
    private String type;
    private String breed;
    private String photoUrl;
    private String gender;
    private String color;
    private String age;
    private Double weight;
    private Boolean neutering;

    private String noticeNumber;
    private String location;
    private String center;
    private String organ;
    private String centerNumber;

    private String heart;
    private String parvo;
    private String corona;
    private String canine;

    // Keep the Search detail response compatible with clients that read status.
    public String getStatus() {
        return state;
    }

    public static AnimalDetailResponse of(Animal animal, Health health, RescueInfo rescue) {
        return AnimalDetailResponse.builder()
                .animalId(animal.getId())
                .state(animal.getState())
                .type(animal.getUpKind())
                .breed(animal.getBreed())
                .photoUrl(animal.getPhotourl())
                .gender(animal.getGender())
                .color(animal.getColor())
                .age(animal.getAge())
                .weight(animal.getWeight() == null ? null : animal.getWeight().doubleValue())
                .neutering(animal.getNeutering())

                .noticeNumber(rescue != null ? rescue.getNumber() : null)
                .location(rescue != null ? rescue.getLocation() : null)
                .center(rescue != null ? rescue.getCenter() : null)
                .organ(rescue != null ? rescue.getOrgan() : null)
                .centerNumber(rescue != null ? rescue.getCenternumber() : null)

                .heart(health != null ? health.getHeart() : NOT_VACCINATED)
                .parvo(health != null ? health.getParvo() : NOT_VACCINATED)
                .corona(health != null ? health.getCorona() : NOT_VACCINATED)
                .canine(health != null ? health.getCanine() : NOT_VACCINATED)
                .build();
    }
}
