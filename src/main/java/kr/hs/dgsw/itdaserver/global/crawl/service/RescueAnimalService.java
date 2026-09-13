package kr.hs.dgsw.itdaserver.global.crawl.service;


import kr.hs.dgsw.itdaserver.global.crawl.dto.RescueAnimalItem;
import kr.hs.dgsw.itdaserver.global.crawl.dto.RescueAnimalResult;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Health;
import kr.hs.dgsw.itdaserver.global.crawl.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.global.crawl.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.RescueInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
@RequiredArgsConstructor
public class RescueAnimalService {

    private final AnimalRepository animalRepository;
    private final HealthRepository healthRepository;
    private final ObjectMapper objectMapper;
    String serviceKey = "ZOKEUQnZgTkQrP3k4UDFal4%2FKNjEqn65q2vM7G18%2BaQ1h5UHXXCwnGp2zTor0FCb9PBY4e%2FZFSEKljjIpBzs5g%3D%3D";

    private final RescueInfoRepository rescueInfoRepository;
    private static final int NUM_OF_ROWS = 100;
    public void fetchResueAnimals() throws Exception{

        HttpClient client = HttpClient.newBuilder()
                .build();
        ObjectMapper objectMapper = new ObjectMapper();

        int pageNo = 1;
        int totalPage = 1;

        while(pageNo<= totalPage){

            RescueAnimalResult result = requestPage(client, objectMapper, pageNo);

            int totalCount = result.response.body.totalCount;
            totalPage = (int) Math.ceil((double) totalCount / NUM_OF_ROWS);

            for(RescueAnimalItem item : result.response.body.items.item){
                saveIfNew(item);
            }

            pageNo++;
            Thread.sleep(300);
        }
    }

    private RescueAnimalResult requestPage(HttpClient client, ObjectMapper objectMapper, int pageNo) throws Exception{
        String requestUrl = "https://apis.data.go.kr/1543061/abandonmentPublicService_v2/abandonmentPublic_v2"
                + "?serviceKey=" + serviceKey
                + "&upr_cd=6270000"
                + "&numOfRows=" + NUM_OF_ROWS
                + "&pageNo=" + pageNo
                + "&_type=json";



        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(requestUrl))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request,HttpResponse.BodyHandlers.ofString());



        return objectMapper.readValue(response.body(), RescueAnimalResult.class);
    }

    private void saveIfNew(RescueAnimalItem item){
        if(rescueInfoRepository.findByNumber(item.noticeNo).isPresent()){
            return;
        }

        Float weight = Float.parseFloat(item.weight.replace("(Kg)", "").replace(",", ".").trim());
        Boolean neutering = "Y".equals(item.neuterYn);


        RescueInfo rescueInfo = RescueInfo.builder()
                .number(item.noticeNo)
                .center(item.careNm)
                .centernumber(item.careTel)
                .organ(item.orgNm)
                .location(item.careAddr)
                .build();


        Animal animal = Animal.builder()
                .photourl(item.popfile1)
                .gender(item.sexCd)
                .breed(item.kindFullNm)
                .color(item.colorCd)
                .age(item.age)
                .weight(weight)
                .neutering(neutering)
                .rescueInfo(rescueInfo)
                .build();

        String hasHeartworm = "미접종";
        String hasParvo = "미접종";
        String hasCorona  = "미접종";
        String hasHong = "미접종";

        if (item.healthChk != null) {
            hasHeartworm = item.healthChk.contains("사상충") ? "접종" : "미정종";
            hasParvo = item.healthChk.contains("파보") ? "접종" : "미정종";
            hasCorona = item.healthChk.contains("코로나") ? "접종" : "미정종";
            hasHong = item.healthChk.contains("홍역") ? "접종" : "미정종";
        }

        Health health = Health.builder()
                        .parvo(hasParvo)
                        .heart(hasHeartworm)
                        .corona(hasCorona)
                        .canine(hasCorona)
                        .animal(animal)
                        .build();

        System.out.println(item);
        rescueInfoRepository.save(rescueInfo);
        animalRepository.save(animal);
        healthRepository.save(health);

    }
}