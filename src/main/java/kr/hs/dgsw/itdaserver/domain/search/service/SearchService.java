package kr.hs.dgsw.itdaserver.domain.search.service;

import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Health;
import kr.hs.dgsw.itdaserver.global.crawl.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.global.crawl.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.RescueInfoRepository;
import kr.hs.dgsw.itdaserver.domain.animal.repository.query.AnimalQueryRepository;
import kr.hs.dgsw.itdaserver.domain.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.search.dto.response.AnimalDetailResponse;
import kr.hs.dgsw.itdaserver.domain.search.dto.response.SearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {

    private final AnimalQueryRepository animalQueryRepository;
    private final AnimalRepository animalRepository;
    private final HealthRepository healthInfoRepository;

    public Page<SearchResponse> searchAnimals(SearchRequest request, Pageable pageable) {
        Page<Animal> animalPage = animalQueryRepository.findMatchingAnimals(request, pageable);
        return animalPage.map(SearchResponse::of);
    }

    public AnimalDetailResponse getAnimalDetail(Long animalId) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new NotFoundException("해당 유기견 정보를 찾을 수 없습니다. ID: " + animalId));

        Health health = healthInfoRepository.findByAnimal(animal).orElse(null);
        RescueInfo rescue = animal.getRescueInfo();

        return AnimalDetailResponse.of(animal, health, rescue);
    }
}