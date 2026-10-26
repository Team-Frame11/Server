package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;

public record AnimalBreedResponse(
        String number,
        String breed
) {

    public static AnimalBreedResponse from(Animal animal){
        RescueInfo rescueInfo = animal.getRescueInfo();
        return new AnimalBreedResponse(
                rescueInfo.getNumber(),
                animal.getBreed()
        );
    }
}
