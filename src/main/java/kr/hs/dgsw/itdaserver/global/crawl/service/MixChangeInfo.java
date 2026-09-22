package kr.hs.dgsw.itdaserver.global.crawl.service;

import kr.hs.dgsw.itdaserver.global.crawl.dto.request.MixBreedRequest;
import kr.hs.dgsw.itdaserver.global.crawl.dto.request.MixRequest;
import kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix.MixInfoResponse;
import kr.hs.dgsw.itdaserver.global.crawl.dto.response.mix.MixResponse;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.port.MixChangeService;
import kr.hs.dgsw.itdaserver.global.crawl.repository.AnimalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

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
    public void mixChange(){
        log.info("믹스견 품종 확인 시작");
        List<Animal> animals = animalRepository.findByKindNm(breed);
        List<MixRequest> list = new ArrayList<>();



        for(Animal animal : animals){
            MixRequest mixRequest = new MixRequest(animal.getId(), animal.getPhotourl());
            list.add(mixRequest);
        }
        MixBreedRequest request = new MixBreedRequest(list);
        send(request);
        log.info("품종 변환 요청 보냄 전송한 교체 수 " + request.breeds().size());
    }

    @Async
    public void send(MixBreedRequest request){

        int count = 0;

        MixResponse mixResponse =  restClient.post()
                .uri(URI.create("임시"))
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(MixResponse.class);

        if(mixResponse == null){
            log.warn("받은 json이 null임");
            return;
        }

        var mix = mixResponse.mixInfoResponses();

        for(MixInfoResponse m : mix){
            Long id =  Long.parseLong(m.map().get("id"));
            String breed = m.map().get("breed");

            Animal animal = animalRepository.findById(id).orElseThrow();

            animal.setBreed(breed);
            log.info("바꾼놈: " + id);
            count++;
        }


        log.info("품종 교체 성공 교체 성공 수: " + count);
    }
}
