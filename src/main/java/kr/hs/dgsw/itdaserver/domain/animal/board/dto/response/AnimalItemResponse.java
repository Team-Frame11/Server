package kr.hs.dgsw.itdaserver.domain.animal.board.dto.response;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;

public record AnimalItemResponse(
        Long animalId,
        String photoUrl,
        String type,
        String breed,
        String gender,
        String age,
        Double weight,
        String state,
        String location,
        String center,
        String noticeNumber,
        Boolean hide
) {
    public static AnimalItemResponse from(Animal animal) {
        RescueInfo rescue = animal.getRescueInfo();
        return new AnimalItemResponse(
                animal.getId(),
                animal.getPhotourl(),
                animal.getUpKind(),
                animal.getBreed(),
                animal.getGender(),
                animal.getAge(),
                animal.getWeight() == null ? null : animal.getWeight().doubleValue(),
                animal.getState(),
                rescue != null ? rescue.getLocation() : null,
                rescue != null ? rescue.getCenter() : null,
                rescue != null ? rescue.getNumber() : null,
                animal.getHide()
        );
    }
}
