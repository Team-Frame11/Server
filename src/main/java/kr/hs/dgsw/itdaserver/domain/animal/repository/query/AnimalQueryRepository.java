package kr.hs.dgsw.itdaserver.domain.animal.repository.query;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.search.dto.request.SearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static kr.hs.dgsw.itdaserver.domain.animal.entity.QAnimal.animal;
import static kr.hs.dgsw.itdaserver.domain.animal.entity.QRescueInfo.rescueInfo;

@Repository
@RequiredArgsConstructor
public class AnimalQueryRepository {

    private final JPAQueryFactory queryFactory;

    public Page<Animal> findMatchingAnimals(SearchRequest request, Pageable pageable) {
        List<Animal> content = queryFactory
                .selectFrom(animal)
                .leftJoin(rescueInfo).on(rescueInfo.animal.eq(animal))
                .where(searchConditions(request))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = queryFactory
                .select(animal.count())
                .from(animal)
                .leftJoin(rescueInfo).on(rescueInfo.animal.eq(animal))
                .where(searchConditions(request));

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    private Predicate[] searchConditions(SearchRequest request) {
        return new Predicate[]{
                breedEq(request.getBreed()),
                genderEq(request.getGender()),
                ageBetween(request.getMinAge(), request.getMaxAge()),
                weightBetween(request.getMinWeight(), request.getMaxWeight()),
                neuteringEq(request.getNeutering()),
                colorEq(request.getColor()),
                organEq(request.getOrgan()),
                locationContains(request.getLocation()),
                centerContains(request.getCenter())
        };
    }

    private BooleanExpression breedEq(String breed) {
        if (!StringUtils.hasText(breed)) return null;
        return animal.breed.eq(breed);
    }

    private BooleanExpression genderEq(String gender) {
        if (!StringUtils.hasText(gender) || "ANY".equalsIgnoreCase(gender)) return null;
        return animal.gender.eq(gender);
    }

    private BooleanExpression ageBetween(Integer minAge, Integer maxAge) {
        if (minAge == null && maxAge == null) return null;
        if (minAge != null && maxAge != null) return animal.age.between(minAge, maxAge);
        if (minAge != null) return animal.age.goe(minAge);
        return animal.age.loe(maxAge);
    }

    private BooleanExpression weightBetween(Double minWeight, Double maxWeight) {
        if (minWeight == null && maxWeight == null) return null;
        if (minWeight != null && maxWeight != null) return animal.weight.between(minWeight, maxWeight);
        if (minWeight != null) return animal.weight.goe(minWeight);
        return animal.weight.loe(maxWeight);
    }

    private BooleanExpression neuteringEq(Boolean neutering) {
        if (neutering == null) return null;
        return animal.neutering.eq(neutering);
    }

    private BooleanExpression colorEq(String color) {
        if (!StringUtils.hasText(color)) return null;
        return animal.color.eq(color);
    }

    private BooleanExpression organEq(String organ) {
        if (!StringUtils.hasText(organ)) return null;
        return rescueInfo.organ.eq(organ);
    }

    private BooleanExpression locationContains(String location) {
        if (!StringUtils.hasText(location)) return null;
        return rescueInfo.location.contains(location);
    }

    private BooleanExpression centerContains(String center) {
        if (!StringUtils.hasText(center)) return null;
        return rescueInfo.center.contains(center);
    }
}