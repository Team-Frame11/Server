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
import java.util.Optional;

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

        List<MixRequest> list = animalRepository.findByKindNm(MIX_BREED).stream()
                .map(animal -> new MixRequest(animal.getId().intValue(), animal.getPhotourl()))
                .toList();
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
        for (MixInfoResponse m : mixResponse.mixInfoResponses()) {
            if (m == null || m.id() == null || m.breed() == null || m.breed().isBlank()) {
                log.warn("id 또는 breed가 없는 결과를 건너뜁니다: {}", m);
                skipped++;
                continue;
            }
            Optional<Animal> found = animalRepository.findById(m.id());
            if (found.isEmpty()) {
                log.warn("id {}에 해당하는 동물이 없어 건너뜁니다.", m.id());
                skipped++;
                continue;
            }
            Animal animal = found.get();
            animal.setBreed(m.breed());
            animal.setKindNm(m.breed());
            changed++;
        }

        log.info("품종 교체 완료 성공: {}, 건너뜀: {}", changed, skipped);
    }
}
