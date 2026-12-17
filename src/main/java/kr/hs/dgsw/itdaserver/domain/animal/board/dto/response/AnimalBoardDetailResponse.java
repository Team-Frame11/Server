package kr.hs.dgsw.itdaserver.domain.animal.board.dto.response;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Health;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;

public record AnimalBoardDetailResponse(
        Long animalId,
        String photoUrl,
        String type,
        String breed,
        String gender,
        String age,
        Double weight,
        String color,
        Boolean neutering,
        String state,
        String noticeNumber,
        String location,
        String center,
        String organ,
        String centerNumber,
        String heart,
        String parvo,
        String corona,
        String canine,
        Boolean hide,
        String sourceUrl
) {
    private static final String NOT_VACCINATED = "미접종";

    public static AnimalBoardDetailResponse of(Animal animal, Health health) {
        RescueInfo rescue = animal.getRescueInfo();
        return new AnimalBoardDetailResponse(
                animal.getId(),
                animal.getPhotourl(),
                animal.getUpKind(),
                animal.getBreed(),
                animal.getGender(),
                animal.getAge(),
                animal.getWeight() == null ? null : animal.getWeight().doubleValue(),
                animal.getColor(),
                Boolean.TRUE.equals(animal.getNeutering()),
                animal.getState(),
                rescue != null ? rescue.getNumber() : null,
                rescue != null ? rescue.getLocation() : null,
                rescue != null ? rescue.getCenter() : null,
                rescue != null ? rescue.getOrgan() : null,
                rescue != null ? rescue.getCenternumber() : null,
                health != null ? health.getHeart() : NOT_VACCINATED,
                health != null ? health.getParvo() : NOT_VACCINATED,
                health != null ? health.getCorona() : NOT_VACCINATED,
                health != null ? health.getCanine() : NOT_VACCINATED,
                animal.getHide(),
                rescue != null ? rescue.getSourceUrl() : null
        );
    }
}
