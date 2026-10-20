package kr.hs.dgsw.itdaserver.global.crawl.service;



import kr.hs.dgsw.itdaserver.global.crawl.dto.response.RescueAnimalResponse;
import kr.hs.dgsw.itdaserver.global.crawl.dto.response.main.RescueAnimalInfo;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.global.crawl.entity.Health;
import kr.hs.dgsw.itdaserver.global.crawl.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.global.crawl.port.RescuesAnimalService;
import kr.hs.dgsw.itdaserver.global.crawl.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.global.crawl.repository.RescueInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
@Slf4j
public class RescuAnimalApi implements RescuesAnimalService {

    private final AnimalRepository animalRepository;
    private final HealthRepository healthRepository;
    String url = "https://apis.data.go.kr/1543061/abandonmentPublicService_v2/abandonmentPublic_v2";
    String serviceKey = "ZOKEUQnZgTkQrP3k4UDFal4%2FKNjEqn65q2vM7G18%2BaQ1h5UHXXCwnGp2zTor0FCb9PBY4e%2FZFSEKljjIpBzs5g%3D%3D";

    private final RescueInfoRepository rescueInfoRepository;
    private static final int NUM_OF_ROWS = 100;
    private static final long REQUEST_PER_SECOND_GUARD_MS = 300;

    private static final String NORMAL_RESULT_CODE = "00";
    private static final Set<String> RETRYABLE_RESULT_CODES = Set.of("01", "05", "23");

    int totalPage = 1;
    int page = 1;

    int count = 0;
    int check = 0;

    @Override
    public void fetchResueAnimals() throws Exception {

        log.info("조회 시작");
        count = 0;
        check = 0;

        RestClient restClient = RestClient.create();

        RescueAnimalResponse result = requestUrl(restClient, builderUrl(page, NUM_OF_ROWS));

        int totalCount = result.response().body().totalCount();
        totalPage = (int) Math.ceil((double) totalCount / NUM_OF_ROWS);



        for(int i = page; i<= totalPage; i++){


            RescueAnimalResponse response = requestUrl(restClient, builderUrl(i, NUM_OF_ROWS));

            var item =  response.response().body().items().item();

            if(item == null){
                continue;
            }
            for(RescueAnimalInfo detail : item){
                if(rescueInfoRepository.findByNumber(detail.noticeNo()).isEmpty()) {
                    saveIfNew(detail);
                    count++;
                }
                check++;
            }
            totalPage++;
            Thread.sleep(REQUEST_PER_SECOND_GUARD_MS);
        }

        log.info("조회 끝 발견된 동물: " + check + ", 새로 가져온 동물: " + count);
    }

    private void saveIfNew(RescueAnimalInfo detail){
        String sex = detail.sexCd().equals("M") ? "수컷" : "암컷";
        Float weight = Float.parseFloat(detail.weight().replace("(Kg)", "").replace(",", ".").trim());
        Boolean neuterYn = detail.neuterYn().equals("Y") ? true : false;

        String hasHeartworm = "미접종";
        String hasParvo = "미접종";
        String hasCorona  = "미접종";
        String hasHong = "미접종";

        if (detail.healthChk() != null) {
            hasHeartworm = detail.healthChk().contains("사상충") ? "접종" : "미접종";
            hasParvo = detail.healthChk().contains("파보") ? "접종" :  "미접종";
            hasCorona = detail.healthChk().contains("코로나") ? "접종" :  "미접종";
            hasHong = detail.healthChk().contains("홍역") ? "접종" :  "미접종";
        }

        RescueInfo rescueInfo = RescueInfo.builder()
                        .number(detail.noticeNo()).location(detail.happenPlace()).center(detail.careNm()).organ(detail.orgNm()).centernumber(detail.careTel()).build();

        rescueInfoRepository.save(rescueInfo);

        Animal animal = Animal.builder()
                .photourl(detail.popfile1())
                .gender(sex)
                .breed(detail.kindFullNm())
                .color(detail.colorCd())
                .age(detail.age())
                .weight(weight)
                .neutering(neuterYn)
                .rescueInfo(rescueInfo)
                .upKind(detail.upKind())
                .kindNm(detail.kindNm())
                .build();
        animalRepository.save(animal);

        Health health = Health.builder()
                .animal(animal).heart(hasHeartworm).parvo(hasParvo).corona(hasCorona).canine(hasHong).build();
        healthRepository.save(health);
    }

    String builderUrl(int pageNo, int numOfRows){
        return url
                + "?serviceKey=" + serviceKey
                + "&upr_cd=6270000"
                + "&numOfRows=" + numOfRows
                + "&pageNo=" + pageNo
                + "&_type=json";
    }

    private RescueAnimalResponse requestUrl(RestClient restClient, String url){

        RescueAnimalResponse response = restClient
                .get()
                .uri(URI.create(url))
                .retrieve()
                .body(RescueAnimalResponse.class);


        return response;
    }
}