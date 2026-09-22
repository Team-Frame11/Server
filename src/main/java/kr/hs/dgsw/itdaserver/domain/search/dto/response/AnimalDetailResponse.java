package kr.hs.dgsw.itdaserver.domain.search.dto.response;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.HealthInfo;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AnimalDetailResponse {

    private Long animalId;
    private String status;
    private String type;
    private String breed;
    private String photoUrl;
    private String gender;
    private String color;
    private Integer age;
    private Double weight;
    private Boolean neutering;

    private String noticeNumber;
    private String location;
    private String center;
    private String organ;
    private String centerNumber;

    private Boolean heart;
    private Boolean parvo;
    private Boolean corona;
    private Boolean canine;

    public static AnimalDetailResponse of(Animal animal, HealthInfo health, RescueInfo rescue) {
        return AnimalDetailResponse.builder()
                .animalId(animal.getId())
                .status(animal.getStatus())
                .type(animal.getType())
                .breed(animal.getBreed())
                .photoUrl(animal.getPhotoUrl())
                .gender(animal.getGender())
                .color(animal.getColor())
                .age(animal.getAge())
                .weight(animal.getWeight())
                .neutering(animal.getNeutering())

                .noticeNumber(rescue != null ? rescue.getNoticeNumber() : null)
                .location(rescue != null ? rescue.getLocation() : null)
                .center(rescue != null ? rescue.getCenter() : null)
                .organ(rescue != null ? rescue.getOrgan() : null)
                .centerNumber(rescue != null ? rescue.getCenterNumber() : null)

                .heart(health != null ? health.getHeart() : null)
                .parvo(health != null ? health.getParvo() : null)
                .corona(health != null ? health.getCorona() : null)
                .canine(health != null ? health.getCanine() : null)
                .build();
    }
}