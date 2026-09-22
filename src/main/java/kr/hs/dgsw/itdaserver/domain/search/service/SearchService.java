package kr.hs.dgsw.itdaserver.domain.search.service;

import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.repository.query.AnimalQueryRepository;
import kr.hs.dgsw.itdaserver.domain.search.dto.request.SearchRequest;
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

    public Page<SearchResponse> searchAnimals(SearchRequest request, Pageable pageable) {
        Page<Animal> animalPage = animalQueryRepository.findMatchingAnimals(request, pageable);
        return animalPage.map(SearchResponse::of);
    }
}