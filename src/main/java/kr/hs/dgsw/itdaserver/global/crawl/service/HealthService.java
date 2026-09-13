package kr.hs.dgsw.itdaserver.global.crawl.service;


import kr.hs.dgsw.itdaserver.global.crawl.dto.AnimalDetail;
import kr.hs.dgsw.itdaserver.global.crawl.dto.AnimalListItem;
import kr.hs.dgsw.itdaserver.global.crawl.dto.ShelterAnimalDetail;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Health;
import kr.hs.dgsw.itdaserver.global.crawl.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.global.crawl.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.RescueInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.beans.Encoder;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final HealthRepository healthRepository;
    private final AnimalRepository animalRepository;
    private final RescueInfoRepository rescueInfoRepository;

    public void saveHealth() throws Exception{

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper objectMapper = new ObjectMapper();

        String listUrl = "https://pawinhand.net/bridge/shelter/animal/recommended/condition"
                + "?shelter_name=%EC%83%81%EC%A3%BC%EC%8B%9C+%EB%8F%99%EB%AC%BC%EB%B3%B4%ED%98%B8%EC%84%BC%ED%84%B0"
                + "&city=%EA%B2%BD%EC%83%81%EB%B6%81%EB%8F%84"
                + "&country=%EC%83%81%EC%A3%BC%EC%8B%9C"
                + "&species=%EB%AA%A8%EB%93%A0+%EB%8F%99%EB%AC%BC"
                + "&breeds=%EC%A0%84%EC%B2%B4"
                + "&offset=0&limit=0";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(listUrl))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<String> listResponse = client.send(request, HttpResponse.BodyHandlers.ofString());

        List<AnimalListItem> animalListItemList = objectMapper.readValue(
                listResponse.body(), new TypeReference<List<AnimalListItem>>() {});

        for(AnimalListItem item : animalListItemList){
            saveIfNew(item, client, objectMapper);
        }
    }

    private void saveIfNew(AnimalListItem item, HttpClient client, ObjectMapper objectMapper) throws Exception {
        RescueInfo rescueInfo = rescueInfoRepository.findByNumber(item.notifynumber)
                .orElseThrow();
        Animal animal = animalRepository.findByRescueInfo(rescueInfo)
                .orElseThrow();

        if (healthRepository.findByAnimal(animal).isPresent()){
            return;
        }

        String encodeId = URLEncoder.encode(item.notifynumber, StandardCharsets.UTF_8);
        String detailUrl = "https://pawinhand.net/bridge/shelter/animal/" + encodeId;

        HttpRequest detailrequest = HttpRequest.newBuilder()
                .uri(URI.create(detailUrl))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<String> detailResponse = client.send(detailrequest, HttpResponse.BodyHandlers.ofString());
        ShelterAnimalDetail detail = objectMapper.readValue(detailResponse.body(), ShelterAnimalDetail.class);

        Health health = Health.builder()
                .heart(detail.heartworm)
                .parvo(detail.parvo)
                .canine(detail.measles)
                .corona(detail.corona)
                .animal(animal)
                .build();

        healthRepository.save(health);

        Thread.sleep(300);
    }
}
