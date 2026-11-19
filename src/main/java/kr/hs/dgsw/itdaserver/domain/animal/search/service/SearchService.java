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
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.ShelterResponse;
import kr.hs.dgsw.itdaserver.domain.user.entity.User;
import kr.hs.dgsw.itdaserver.domain.user.repository.UserRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final AnimalQueryRepository animalQueryRepository;
    private final AnimalRepository animalRepository;
    private final HealthRepository healthRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<String> getDogBreeds() {
        return animalQueryRepository.findDistinctDogBreeds();
    }

    @Transactional(readOnly = true)
    public List<ShelterResponse> getShelters() {
        return animalQueryRepository.findSheltersWithProtectedAnimals();
    }

    @Transactional(readOnly = true)
    public Page<SearchResponse> searchAnimals(SearchRequest request, Pageable pageable) {
        return animalQueryRepository.findAnimals(request, pageable);
    }

    @Transactional
    public void saveRecommendedBreed(Long userId, String breed) {
        User user = userRepository.findForUpdate(userId)
                .orElseThrow(() -> new NotFoundException("유저를 찾을 수 없습니다. ID: " + userId));
        user.updateRecommendedBreed(breed.strip());
        user.completeSurvey();
    }

    @Transactional(readOnly = true)
    public boolean isSurveyComplete(Long userId) {
        return userRepository.findById(userId)
                .map(User::isCheck)
                .orElseThrow(() -> new NotFoundException("유저를 찾을 수 없습니다. ID: " + userId));
    }

    @Transactional(readOnly = true)
    public Page<SearchResponse> getRecommendedAnimals(Long userId, Pageable pageable) {
        String breed = userRepository.findById(userId)
                .map(User::getRecommendedBreed)
                .filter(StringUtils::hasText)
                .orElseThrow(() -> new NotFoundException("저장된 추천 품종이 없습니다."));
        return searchAnimals(SearchRequest.builder().breed(breed).build(), pageable);
    }

    @Transactional(readOnly = true)
    public AnimalDetailResponse getAnimalDetail(Long animalId) {
        Animal animal = animalRepository.findWithRescueInfoById(animalId)
                .orElseThrow(() -> new NotFoundException("해당 유기동물을 찾을 수 없습니다. ID: " + animalId));

        Health health = healthRepository.findByAnimal(animal).orElse(null);
        RescueInfo rescueInfo = animal.getRescueInfo();

        return AnimalDetailResponse.of(animal, health, rescueInfo);
    }

    @Transactional
    public void setHide(Long animalId) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new NotFoundException("해당 유기동물을 찾을 수 없습니다. ID: " + animalId));
        animal.changeHide();
    }
}
