package kr.hs.dgsw.itdaserver.domain.animal.crawl.service;

import kr.hs.dgsw.itdaserver.domain.animal.crawl.config.RescueProperties;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.AnimalBreedResponse;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.RescueAnimalResponse;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.main.RescueAnimalInfo;
import kr.hs.dgsw.itdaserver.domain.animal.crawl.port.RescueAnimalService;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Health;
import kr.hs.dgsw.itdaserver.domain.animal.entity.RescueInfo;
import kr.hs.dgsw.itdaserver.domain.animal.repository.AnimalRepository;
import kr.hs.dgsw.itdaserver.domain.animal.repository.HealthRepository;
import kr.hs.dgsw.itdaserver.domain.animal.repository.RescueInfoRepository;
import kr.hs.dgsw.itdaserver.global.http.HttpClients;
import kr.hs.dgsw.itdaserver.global.s3.ImageStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class RescueAnimalServiceImpl implements RescueAnimalService {

    private static final String URL = "https://apis.data.go.kr/1543061/abandonmentPublicService_v2/abandonmentPublic_v2";
    private static final String PHOTO_FOLDER = "animals";
    private static final int NUM_OF_ROWS = 100;
    private static final long REQUEST_PER_SECOND_GUARD_MS = 300;
    private static final String NORMAL_RESULT_CODE = "00";

    private final AnimalRepository animalRepository;
    private final HealthRepository healthRepository;
    private final RescueInfoRepository rescueInfoRepository;
    private final ImageStorage imageStorage;
    private final RescueProperties rescueProperties;
    private final TransactionTemplate transactionTemplate;
    private final RestClient restClient = HttpClients.withTimeout(Duration.ofSeconds(30)).build();

    @Override
    public void fetchRescueAnimals() throws Exception {
        log.info("조회 시작");
        int count = 0;
        int check = 0;

        RescueAnimalResponse first = requestPage(1);
        if (!isNormalResponse(first, 1)) {
            log.error("첫 페이지 조회에 실패해 조회를 중단합니다.");
            return;
        }
        int totalCount = first.response().body().totalCount();
        int totalPage = (int) Math.ceil((double) totalCount / NUM_OF_ROWS);
        Set<String> fetchedNumbers = new HashSet<>();
        boolean allPagesOk = true;

        if(totalCount == 0){
            log.info("조회 대상 없음");
            return;
        }

        for (int page = 1; page <= totalPage; page++) {
            RescueAnimalResponse response = page == 1 ? first : requestPage(page);
            if (!isNormalResponse(response, page)
                    || response.response().body().items() == null
                    || response.response().body().items().item() == null) {
                allPagesOk = false;
                continue;
            }
            Map<String, RescueAnimalInfo> notices = new LinkedHashMap<>();
            for (RescueAnimalInfo detail : response.response().body().items().item()) {
                if (detail.noticeNo() == null || detail.noticeNo().isBlank()) {
                    log.warn("공고번호 누락으로 건너뜁니다.");
                    continue;
                }
                notices.putIfAbsent(fit(detail.noticeNo(), 50), detail);
            }

            Set<String> existingNumbers = updateExistingNotices(notices);
            for (var notice : notices.entrySet()) {
                String number = notice.getKey();
                fetchedNumbers.add(number);
                if (!existingNumbers.contains(number) && saveAnimal(notice.getValue())) {
                    count++;
                }
                check++;
            }
            Thread.sleep(REQUEST_PER_SECOND_GUARD_MS);
        }

        int deleteCount = 0;
        if (allPagesOk) {
            log.info("조회 끝 삭제 동물 탐색");
            if(fetchedNumbers.isEmpty()){
                log.info("삭제 대상 없음");
            } else{
                deleteCount = deleteIfVoid(fetchedNumbers);
            }
        } else {
            log.warn("실패한 페이지가 있어 삭제를 건너뜁니다.");
        }

        log.info("조회 끝 발견된 동물: {}, 새로 가져온 동물: {}, 삭제한 동물: {}", check, count, deleteCount);
    }

    private Set<String> updateExistingNotices(Map<String, RescueAnimalInfo> notices) {
        if (notices.isEmpty()) {
            return Set.of();
        }
        return transactionTemplate.execute(status -> {
            List<RescueInfoRepository.ExistingNotice> existing = rescueInfoRepository.findExistingNotices(notices.keySet());
            Set<String> existingNumbers = new HashSet<>();
            for (var notice : existing) {
                RescueInfo rescue = notice.getRescueInfo();
                RescueAnimalInfo detail = notices.get(rescue.getNumber());
                rescue.updateCenterAddress(detail.careAddr());
                Animal animal = notice.getAnimal();
                if (animal != null) {
                    animal.updateNoticeStartDate(parseNoticeStartDate(detail.noticeStartDate()));
                }
                existingNumbers.add(rescue.getNumber());
            }
            return existingNumbers;
        });
    }

    private boolean saveAnimal(RescueAnimalInfo detail) {
        Float weight;
        try {
            weight = parseWeight(detail.weight());
        } catch (RuntimeException e) {
            log.warn("공고번호 {} 저장 실패: 체중 값이 올바르지 않습니다. ({})", detail.noticeNo(), detail.weight());
            return false;
        }

        String photoUrl;
        try {
            photoUrl = savePicture(detail.popfile1());
        } catch (RuntimeException e) {
            log.warn("공고번호 {} 사진 업로드 실패: {}", detail.noticeNo(), e.getMessage());
            return false;
        }

        try {
            transactionTemplate.executeWithoutResult(status -> saveIfNew(detail, weight, photoUrl));
            return true;
        } catch (RuntimeException e) {
            imageStorage.delete(photoUrl);
            log.warn("공고번호 {} 저장 실패: {}", detail.noticeNo(), e.getMessage());
            return false;
        }
    }

    private String savePicture(String photoUrl) {
        if (photoUrl == null || photoUrl.isBlank()) {
            throw new IllegalArgumentException("사진 주소가 없습니다.");
        }
        String safeUrl = photoUrl.replace("[", "%5B").replace("]", "%5D");
        byte[] photo = downloadPhoto(safeUrl);
        String contentType = detectImageType(photo);
        if (contentType == null) {
            throw new IllegalArgumentException("사진 형식을 알 수 없습니다.");
        }
        return imageStorage.upload(photo, contentType, PHOTO_FOLDER);
    }

    private byte[] downloadPhoto(String photoUrl) {
        try {
            return requestPhoto(photoUrl);
        } catch (ResourceAccessException e) {
            log.info("사진 다운로드 재시도: {}", photoUrl);
            return requestPhoto(photoUrl);
        }
    }

    private byte[] requestPhoto(String photoUrl) {
        return restClient.get()
                .uri(URI.create(photoUrl))
                .retrieve()
                .body(byte[].class);
    }

    private static String detectImageType(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return null;
        }
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if ((bytes[0] & 0xFF) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G') {
            return "image/png";
        }
        if (bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F') {
            return "image/gif";
        }
        if (bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return "image/webp";
        }
        return null;
    }

    private void saveIfNew(RescueAnimalInfo detail, Float weight, String photoUrl) {


        RescueInfo rescueInfo = RescueInfo.builder()
                .number(fit(detail.noticeNo(), 50))
                .location(fit(detail.happenPlace() != null ? detail.happenPlace() : "정보 없음", 50))
                .center(fit(detail.careNm() != null ? detail.careNm() : "정보 없음", 50))
                .organ(fit(detail.orgNm() != null ? detail.orgNm() : "정보 없음", 50))
                .centerAddress(detail.careAddr())
                .centernumber(fit(detail.careTel() != null  ? detail.careTel() : "정보 없음", 50))
                .build();
        rescueInfoRepository.save(rescueInfo);
        Animal animal = Animal.builder()
                .photourl(fit(photoUrl, 255))
                .gender(toGender(detail.sexCd()))
                .breed(fit(detail.kindFullNm() != null ? detail.kindFullNm() : "미상" , 100))
                .color(fit(detail.colorCd() != null ? detail.colorCd() : "정보 없음", 50))
                .age(fit(detail.age() != null ? detail.age() : "정보 없음", 50))
                .weight(weight)
                .neutering("Y".equals(detail.neuterYn()))
                .rescueInfo(rescueInfo)
                .upKind(fit(detail.upKind() != null ? detail.upKind() : "미상", 10))
                .kindNm(fit(detail.kindNm() != null ? detail.kindNm() : "미상", 50))
                .state(detail.state())
                .noticeStartDate(parseNoticeStartDate(detail.noticeStartDate()))
                .build();
        animalRepository.save(animal);

        String healthChk = detail.healthChk();
        Health health = Health.builder()
                .animal(animal)
                .heart(vaccineStatus(healthChk, "사상충"))
                .parvo(vaccineStatus(healthChk, "파보"))
                .corona(vaccineStatus(healthChk, "코로나"))
                .canine(vaccineStatus(healthChk, "홍역"))
                .build();
        healthRepository.save(health);
    }

    private int deleteIfVoid(Set<String> fetchedNumbers){
        int count = 0;
        List<String> dbNumber = rescueInfoRepository.findByNoticeNumber();

        for(String number : dbNumber){
            if(fetchedNumbers.contains(number)){
                continue;
            }
            try {
                String photoUrl = transactionTemplate.execute(status -> deleteAnimal(number));
                imageStorage.delete(photoUrl);
                count++;
            } catch (RuntimeException e) {
                log.warn("공고번호 {} 삭제 실패: {}", number, e.getMessage());
            }
        }

        return count;
    }

    private String deleteAnimal(String number) {
        Animal animal = animalRepository.findByRescueNumber(number).orElse(null);
        if (animal == null) {
            rescueInfoRepository.deleteByNumber(number);
            return null;
        }
        RescueInfo rescueInfo = animal.getRescueInfo();
        String photoUrl = animal.getPhotourl();
        healthRepository.deleteByAnimal(animal);
        animalRepository.delete(animal);
        rescueInfoRepository.delete(rescueInfo);
        return photoUrl;
    }

    private static LocalDate parseNoticeStartDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.strip(), DateTimeFormatter.BASIC_ISO_DATE);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private static Float parseWeight(String weight) {
        if (weight == null) {
            throw new IllegalArgumentException("체중 값이 없습니다.");
        }
        return Float.parseFloat(weight.replace("(Kg)", "").replace(",", ".").trim());
    }

    private static String toGender(String sexCd) {
        if ("M".equals(sexCd)) {
            return "수컷";
        }
        if ("F".equals(sexCd)) {
            return "암컷";
        }
        return "미상";
    }

    private static String vaccineStatus(String healthChk, String keyword) {
        return healthChk != null && healthChk.contains(keyword) ? "접종" : "미접종";
    }

    private RescueAnimalResponse requestPage(int pageNo) {
        try{
            return restClient.get()
                    .uri(URI.create(buildUrl(pageNo)))
                    .retrieve()
                    .body(RescueAnimalResponse.class);
        } catch (RestClientException e){
            log.warn("{}페이지 요청 실패: {}", pageNo, e.getMessage());
            return null;
        }
    }

    private String buildUrl(int pageNo) {
        return URL
                + "?serviceKey=" + rescueProperties.apiServiceKey()
                + "&upr_cd=6270000"
                + "&numOfRows=" + NUM_OF_ROWS
                + "&pageNo=" + pageNo
                + "&_type=json";
    }

    private boolean isNormalResponse(RescueAnimalResponse response, int pageNo) {
        if (response == null || response.response() == null || response.response().body() == null) {
            log.error("{}페이지 응답이 비어 있습니다.", pageNo);
            return false;
        }
        var header = response.response().header();
        if (header != null && !NORMAL_RESULT_CODE.equals(header.resultCode())) {
            log.error("{}페이지 조회 실패 (resultCode={}, resultMsg={})", pageNo, header.resultCode(), header.resultMsg());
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

    @Override
    public List<AnimalBreedResponse> searchBreed() {
        return animalRepository.findBreedResponses();
    }
}
