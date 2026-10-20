package kr.hs.dgsw.itdaserver.global.crawl.service;

import jakarta.transaction.Transactional;
import kr.hs.dgsw.itdaserver.global.crawl.dto.request.MixBreedRequest;
import kr.hs.dgsw.itdaserver.global.crawl.dto.request.MixRequest;
import kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix.MixInfoResponse;
import kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix.MixResponse;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.port.MixChangeService;
import kr.hs.dgsw.itdaserver.global.crawl.repository.AnimalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.query.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
public class MixChangeInfo implements MixChangeService {


    RestClient restClient = RestClient.create();
    private final AnimalRepository animalRepository;

    String breed = "믹스견";

    @Override
    @Transactional
    public void mixChange(){
        log.info("믹스견 품종 확인 시작");
        List<Animal> animals = animalRepository.findByKindNm(breed);
        List<MixRequest> list = new ArrayList<>();



        for(Animal animal : animals){
            MixRequest mixRequest = new MixRequest(Integer.parseInt(animal.getId().toString()), animal.getPhotourl());
            list.add(mixRequest);
        }
        MixBreedRequest request = new MixBreedRequest(list);
        send(request);
        log.info("품종 변환 요청 보냄 전송한 교체 수 " + request.breeds().size());
    }

    @Transactional
    public void send(MixBreedRequest request) {
        try {
            ResponseEntity<Void> response = restClient.post()
                    .uri(URI.create("https://snowflake-reputably-dreamland.ngrok-free.dev/api/v1/ai/breed/analyze"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("ai서버 현황" + response.getStatusCode());
        } catch (HttpStatusCodeException e) {
            log.error("AI 서버 에러 응답: " + e.getStatusCode() + " / 내용: " + e.getResponseBodyAsString());
        } catch (RestClientException e) {
            log.error("AI 서버 연결 실패: " + e.getMessage());
        }
    }


    @Transactional
    @Override
    public void applyBreeds(MixResponse mixResponse){
        int count = 0;
        if(mixResponse == null){
            log.warn("받은 json이 null임");
            return;
        }

        List<MixInfoResponse> mix = mixResponse.mixInfoResponses();

        if(mix == null){
            log.warn("mix 자체가 null임");
            return;
        }

        log.info(mixResponse.getClass().toString());
        log.info(mix.toString());
        for(MixInfoResponse m : mix) {



            Long id = m.id(); // id값은 null이란다 왜이럴까
            //자바 ㅈㄴ 깐깐하네;;

            String breed = m.breed();

            Animal animal = animalRepository.findById(id).orElseThrow();
            if(breed.equals("믹스견")){
                log.info(id + "는 믹스견임");
            }

            animal.setBreed(breed);
            animal.setKindNm(breed);
            log.info("바꾼놈: " + id + breed);
            count++;
        }


        log.info("품종 교체 성공 교체 성공 수: " + count);
    }
}
