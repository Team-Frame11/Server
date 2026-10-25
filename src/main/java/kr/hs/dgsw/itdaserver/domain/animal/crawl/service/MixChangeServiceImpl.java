package kr.hs.dgsw.itdaserver.domain.animal.crawl.service;

import kr.hs.dgsw.itdaserver.domain.animal.crawl.config.RescueProperties;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.request.MixBreedRequest;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.request.MixRequest;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.mix.MixInfoResponse;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.mix.MixResponse;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.MixChangeService;
import kr.hs.dgsw.itdaserver.domain.animal.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.global.http.HttpClients;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MixChangeServiceImpl implements MixChangeService {

    private static final String MIX_BREED = "믹스견";

    private final AnimalRepository animalRepository;
    private final RescueProperties rescueProperties;
    private final RestClient restClient = HttpClients.withTimeout(Duration.ofSeconds(30)).build();

    @Override
    public void mixChange(){
        log.info("믹스견 품종 확인 시작");
        String aiServerUrl = rescueProperties.aiServerUrl();

        List<MixRequest> list = animalRepository.findMixRequestsByKindNm(MIX_BREED);
        if(list.isEmpty()){
            log.info("믹스견 없음");
            return;
        }
        send(aiServerUrl, new MixBreedRequest(list));
        log.info("품종 변환 요청 보냄 전송한 교체 수 {}", list.size());
    }

    private void send(String aiServerUrl, MixBreedRequest request) {
        try {
            ResponseEntity<Void> response = restClient.post()
                    .uri(URI.create(aiServerUrl))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("ai서버 현황 {}", response.getStatusCode());
        } catch (HttpStatusCodeException e) {
            log.error("AI 서버 에러 응답: {} / 내용: {}", e.getStatusCode(), e.getResponseBodyAsString());
        } catch (RestClientException e) {
            log.error("AI 서버 연결 실패: {}", e.getMessage());
        }
    }

    @Transactional
    @Override
    public void applyBreeds(MixResponse mixResponse){
        if (mixResponse == null || mixResponse.mixInfoResponses() == null) {
            log.warn("받은 품종 결과가 비어 있습니다.");
            return;
        }

        int changed = 0;
        int skipped = 0;
        List<Long> ids = mixResponse.mixInfoResponses().stream()
                .filter(m -> m != null && m.id() != null)
                .map(MixInfoResponse::id)
                .toList();
        Map<Long, Animal> animals = animalRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Animal::getId, Function.identity()));

        for (MixInfoResponse m : mixResponse.mixInfoResponses()) {
            if (m == null || m.id() == null || m.breed() == null || m.breed().isBlank()) {
                log.warn("id 또는 breed가 없는 결과를 건너뜁니다: {}", m);
                skipped++;
                continue;
            }
            Animal animal = animals.get(m.id());
            if (animal == null) {
                log.warn("id {}에 해당하는 동물이 없어 건너뜁니다.", m.id());
                skipped++;
                continue;
            }
            animal.setBreed(m.breed());
            animal.setKindNm(m.breed());
            changed++;
        }

        log.info("품종 교체 완료 성공: {}, 건너뜀: {}", changed, skipped);
    }
}
