package kr.hs.dgsw.itdaserver.global.crawl.service;


import kr.hs.dgsw.itdaserver.global.crawl.dto.AnimalDetail;
import kr.hs.dgsw.itdaserver.global.crawl.dto.AnimalListItem;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Health;
import kr.hs.dgsw.itdaserver.global.crawl.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.global.crawl.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.RescueInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final RescueInfoRepository rescueInfoRepository;

    public void crawlAndSave() throws Exception{

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        String listUrl = "https://pawinhand.net/bridge/shelter/animal/recommended/condition"
                + "?shelter_name=%EC%83%81%EC%A3%BC%EC%8B%9C+%EB%8F%99%EB%AC%BC%EB%B3%B4%ED%98%B8%EC%84%BC%ED%84%B0"
                + "&city=%EA%B2%BD%EC%83%81%EB%B6%81%EB%8F%84"
                + "&country=%EC%83%81%EC%A3%BC%EC%8B%9C"
                + "&species=%EB%AA%A8%EB%93%A0+%EB%8F%99%EB%AC%BC"
                + "&breeds=%EC%A0%84%EC%B2%B4"
                + "&offset=0&limit=0";

        HttpRequest listRequest = HttpRequest.newBuilder()
                .uri(URI.create(listUrl))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<String> listResponse = client.send(listRequest, HttpResponse.BodyHandlers.ofString());

        List<AnimalListItem> animalListItemList = mapper.readValue(
                listResponse.body(), new TypeReference<List<AnimalListItem>>() {});

        for (AnimalListItem item : animalListItemList){
            try{
                saveIfNew(item, client, mapper);
            } catch (Exception e){
                log.error("동물 저장 실패 - notifynumber: {} 사유: {}", item.notifynumber, e.getMessage());
            }

        }
    }

    private void saveIfNew(AnimalListItem item, HttpClient client, ObjectMapper mapper) throws Exception {
        if (rescueInfoRepository.findByNumber(item.notifynumber).isPresent()){
            return;
        }

        String encodeId = URLEncoder.encode(item.notifynumber, StandardCharsets.UTF_8);
        String detailURI = "https://pawinhand.net/bridge/animal/" + encodeId;

        HttpRequest detailRequest = HttpRequest.newBuilder()
                .uri(URI.create(detailURI))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<String> detailResponse = client.send(detailRequest, HttpResponse.BodyHandlers.ofString());
        if(detailResponse.statusCode() != 200){
            log.warn("상세 정보 요청 실패 - notifynumber: {}, statusCode: {}", item.notifynumber, detailResponse.statusCode());
            return;
        }
        AnimalDetail detail = mapper.readValue(detailResponse.body(), AnimalDetail.class);


        if(detail.weight == null){
            log.warn("체중 정보 없음 - {}", item.notifynumber);
            return;
        }
        String weightOnly = detail.weight.replace("(Kg)", "").trim();
        Float weight = Float.parseFloat(weightOnly);
        Boolean neutering = "Y".equals(detail.neutering);

        RescueInfo rescueInfo = RescueInfo.builder()
                .location(detail.location)
                .organ(detail.organ)
                .centernumber(detail.centernumber)
                .number(detail.number)
                .center(detail.center)
                .build();

        Animal animal = Animal.builder()
                .photourl(detail.photourl)
                .gender(detail.gender)
                .age(detail.age)
                .color(detail.color)
                .breed(detail.breed)
                .weight(weight)
                .neutering(neutering)
                .rescueInfo(rescueInfo)
                .build();

        System.out.println(animal.getBreed() + " / " + animal.getWeight() + " / " + animal.getNeutering());

        rescueInfoRepository.save(rescueInfo);
        animalRepository.save(animal);
        Thread.sleep(300);
    }
}
