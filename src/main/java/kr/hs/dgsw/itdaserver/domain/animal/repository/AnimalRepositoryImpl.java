package kr.hs.dgsw.itdaserver.domain.animal.repository;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.match.dto.request.MatchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

import static kr.hs.dgsw.itdaserver.domain.animal.entity.QAnimal.animal;
import static kr.hs.dgsw.itdaserver.domain.breed.entity.QBreed.breed;

@Repository
@RequiredArgsConstructor
public class AnimalRepositoryImpl implements AnimalRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Animal> findMatchCandidates(MatchRequest condition) {
        return queryFactory
                .selectFrom(animal)
                .join(animal.matchBreed, breed).fetchJoin()
                .where(
                        spaceFilter(condition.getLivingSpace()),
                        allergyFilter(condition.getHasAllergy()),
                        childFilter(condition.getHasChild()),
                        petFilter(condition.getPetCount())
                )
                .fetch();
    }

    private BooleanExpression spaceFilter(String livingSpace) {
        if (livingSpace == null || livingSpace.isBlank()) return null;

        switch (livingSpace) {
            case "원룸":
            case "오피스텔":
                return animal.weight.lt(10.0);
            case "아파트":
            case "빌라":
                return animal.weight.lt(25.0);
            default:
                return null;
        }
    }

    private BooleanExpression allergyFilter(boolean hasAllergy) {
        return hasAllergy ? breed.shedding.loe(2) : null;
    }

    private BooleanExpression childFilter(boolean hasChild) {
        return hasChild ? breed.goodWithChildren.goe(3) : null;
    }

    private BooleanExpression petFilter(int petCount) {
        return petCount > 0 ? breed.goodWithOtherDogs.goe(3) : null;
    }
}