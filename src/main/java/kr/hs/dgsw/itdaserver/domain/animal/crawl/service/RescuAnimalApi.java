package kr.hs.dgsw.itdaserver.domain.animal.crawl.service;



import kr.hs.dgsw.itdaserver.global.s3.ImageStorage;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.config.RescueProperties;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.RescueAnimalResponse;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.main.RescueAnimalInfo;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.entity.Health;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.RescuesAnimalService;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.repository.RescueInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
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
    private final RestClient restClient;
    private final ImageStorage imageStorage;
    String url = "https://apis.data.go.kr/1543061/abandonmentPublicService_v2/abandonmentPublic_v2";
    private final RescueProperties rescueProperties;
    private final TransactionTemplate transactionTemplate;

    private final RescueInfoRepository rescueInfoRepository;
    private static final int NUM_OF_ROWS = 100;
    private static final long REQUEST_PER_SECOND_GUARD_MS = 300;

    private static final String NORMAL_RESULT_CODE = "00";
    private static final Set<String> RETRYABLE_RESULT_CODES = Set.of("01", "05", "23");


    @Override
    public void fetchResueAnimals() throws Exception {

        log.info("조회 시작");
        int totalPage;
        int page = 1;
        int count = 0;
        int check = 0;

        RestClient restClient = RestClient.create();

        RescueAnimalResponse result = requestUrl(restClient, builderUrl(page, NUM_OF_ROWS));
        if (!isNormalResponse(result, page)) {
            log.error("첫 페이지 조회에 실패해 조회를 중단합니다.");
            return;
        }

        int totalCount = result.response().body().totalCount();
        totalPage = (int) Math.ceil((double) totalCount / NUM_OF_ROWS);



        for(int i = page; i<= totalPage; i++){


            RescueAnimalResponse response = requestUrl(restClient, builderUrl(i, NUM_OF_ROWS));
            if (!isNormalResponse(response, i)) {
                continue;
            }

            var item =  response.response().body().items().item();

            if(item == null){
                continue;
            }
            for(RescueAnimalInfo detail : item){
                if(rescueInfoRepository.findByNumber(detail.noticeNo()).isEmpty()) {
                    try {
                        String s3url =  savePicture(detail.popfile1());
                        transactionTemplate.executeWithoutResult(status -> saveIfNew(detail, s3url));
                        count++;
                    } catch (RuntimeException e) {
                        log.warn("공고번호 " + detail.noticeNo() + " 저장 실패: " + e.getMessage());
                    }
                }
                check++;
            }
            Thread.sleep(REQUEST_PER_SECOND_GUARD_MS);
        }

        log.info("조회 끝 발견된 동물: " + check + ", 새로 가져온 동물: " + count);
    }

    private String savePicture(String photoUrl){
        ResponseEntity<byte[]> photo = RestClient.create().get()
                .uri(URI.create(photoUrl))
                .retrieve()
                .toEntity(byte[].class);
        MediaType type = photo.getHeaders().getContentType();
        String contentType = type.getType() + "/" + type.getSubtype();
        return imageStorage.upload(photo.getBody(), contentType, "animals");
    }

    private void saveIfNew(RescueAnimalInfo detail, String s3photorul){



        String sex = "M".equals(detail.sexCd()) ? "수컷" : "F".equals(detail.sexCd()) ? "암컷" : "미상";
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
                        .number(fit(detail.noticeNo(), 50)).location(fit(detail.happenPlace(), 50)).center(fit(detail.careNm(), 50)).organ(fit(detail.orgNm(), 50)).centernumber(fit(detail.careTel(), 50)).build();

        rescueInfoRepository.save(rescueInfo);

        Animal animal = Animal.builder()
                .photourl(fit(s3photorul, 255))
                .gender(sex)
                .breed(fit(detail.kindFullNm(), 100))
                .color(fit(detail.colorCd(), 50))
                .age(fit(detail.age(), 50))
                .weight(weight)
                .neutering(neuterYn)
                .rescueInfo(rescueInfo)
                .upKind(fit(detail.upKind(), 10))
                .kindNm(fit(detail.kindNm(), 50))
                .build();
        animalRepository.save(animal);

        Health health = Health.builder()
                .animal(animal).heart(hasHeartworm).parvo(hasParvo).corona(hasCorona).canine(hasHong).build();
        healthRepository.save(health);
    }

    String builderUrl(int pageNo, int numOfRows){
        return url
                + "?serviceKey=" + rescueProperties.apiServiceKey()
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

    private boolean isNormalResponse(RescueAnimalResponse response, int pageNo) {
        if (response == null || response.response() == null || response.response().body() == null) {
            log.error(pageNo + "페이지 응답이 비어 있습니다.");
            return false;
        }
        var header = response.response().header();
        if (header != null && !NORMAL_RESULT_CODE.equals(header.resultCode())) {
            log.error(pageNo + "페이지 조회 실패 (resultCode=" + header.resultCode() + ", resultMsg=" + header.resultMsg() + ")");
            return false;
        }
        return true;
    }

    private static String fit(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
