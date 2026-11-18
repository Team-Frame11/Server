package kr.hs.dgsw.itdaserver.domain.animal.board.service;

import kr.hs.dgsw.itdaserver.domain.animal.board.dto.response.AnimalBoardDetailResponse;
import kr.hs.dgsw.itdaserver.domain.animal.board.dto.response.AnimalItemResponse;
import kr.hs.dgsw.itdaserver.domain.animal.board.dto.response.AnimalPageResponse;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Health;
import kr.hs.dgsw.itdaserver.domain.animal.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.domain.animal.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnimalBoardService {

    private static final String PROTECTED_STATE = "보호중";
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    private final AnimalRepository animalRepository;
    private final HealthRepository healthRepository;

    public AnimalPageResponse getAnimals(int page, int size, String type) {
        int pageIndex = Math.max(page, 1) - 1;
        int pageSize = size > 0 ? Math.min(size, MAX_SIZE) : DEFAULT_SIZE;
        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "id"));

        Page<Animal> animals = StringUtils.hasText(type)
                ? animalRepository.findByStateAndUpKind(PROTECTED_STATE, type.trim(), pageable)
                : animalRepository.findByState(PROTECTED_STATE, pageable);

        return AnimalPageResponse.from(animals.map(AnimalItemResponse::from));
    }

    public AnimalBoardDetailResponse getAnimal(Long animalId) {
        Animal animal = animalRepository.findWithRescueInfoById(animalId)
                .orElseThrow(() -> new NotFoundException("해당 유기견 정보를 찾을 수 없습니다. ID: " + animalId));
        Health health = healthRepository.findByAnimal(animal).orElse(null);
        return AnimalBoardDetailResponse.of(animal, health);
    }

    @Transactional
    public void setHide(Long animalId){
        Animal animal = animalRepository.findWithRescueInfoById(animalId)
                .orElseThrow(() -> new NotFoundException("해당 유기견 정보를 찾을 수 없습니다. ID: " + animalId));
        animal.changeHide();
    }
}
