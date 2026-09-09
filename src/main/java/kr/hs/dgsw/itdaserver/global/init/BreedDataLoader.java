package kr.hs.dgsw.itdaserver.global.init;

import jakarta.annotation.PostConstruct;
import kr.hs.dgsw.itdaserver.domain.breed.entity.Breed;
import kr.hs.dgsw.itdaserver.domain.breed.repository.BreedRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class BreedDataLoader {

    private final BreedRepository breedRepository;

    @PostConstruct
    public void loadCsvData() {
        if (breedRepository.count() > 0) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/dog_breeds.csv")), StandardCharsets.UTF_8))) {

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Breed breed = Breed.builder()
                        .nameEn(data[0].trim())
                        .nameKo(data[1].trim())
                        .goodWithChildren(Integer.parseInt(data[2]))
                        .goodWithOtherDogs(Integer.parseInt(data[3]))
                        .shedding(Integer.parseInt(data[4]))
                        .goodWithStrangers(Integer.parseInt(data[5]))
                        .playfulness(Integer.parseInt(data[6]))
                        .trainability(Integer.parseInt(data[7]))
                        .energy(Integer.parseInt(data[8]))
                        .barking(Integer.parseInt(data[9]))
                        .build();

                breedRepository.save(breed);
            }

        } catch (Exception e) {
            log.error("품종 CSV 데이터를 불러오는 중 오류가 발생했습니다.", e);
        }
    }
}