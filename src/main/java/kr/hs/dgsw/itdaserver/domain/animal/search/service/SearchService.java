package kr.hs.dgsw.itdaserver.domain.animal.search.service;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Health;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.domain.animal.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.domain.animal.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.domain.animal.repository.query.AnimalQueryRepository;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.AnimalDetailResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final AnimalQueryRepository animalQueryRepository;
    private final AnimalRepository animalRepository;
    private final HealthRepository healthRepository;

    @Transactional(readOnly = true)
    public List<String> getDogBreeds() {
        return animalQueryRepository.findDistinctDogBreeds();
    }

    @Transactional(readOnly = true)
    public Page<SearchResponse> searchAnimals(SearchRequest request, Pageable pageable) {
        return animalQueryRepository.findMatchingAnimals(request, pageable);
    }

    @Transactional(readOnly = true)
    public AnimalDetailResponse getAnimalDetail(Long animalId) {
        Animal animal = animalRepository.findWithRescueInfoById(animalId)
                .orElseThrow(() -> new NotFoundException("해당 유기동물을 찾을 수 없습니다. ID: " + animalId));

        Health health = healthRepository.findByAnimal(animal).orElse(null);
        RescueInfo rescueInfo = animal.getRescueInfo();

        return AnimalDetailResponse.of(animal, health, rescueInfo);
    }
}
