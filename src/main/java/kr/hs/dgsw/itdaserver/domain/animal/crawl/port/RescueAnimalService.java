package kr.hs.dgsw.itdaserver.domain.animal.crawl.port;

import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.AnimalBreedResponse;

import java.util.List;

public interface RescueAnimalService {

    void fetchRescueAnimals() throws Exception;

    List<AnimalBreedResponse> searchBreed() throws Exception;
}
