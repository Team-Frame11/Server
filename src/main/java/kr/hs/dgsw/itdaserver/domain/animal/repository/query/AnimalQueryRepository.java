package kr.hs.dgsw.itdaserver.domain.animal.repository.query;

import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import kr.hs.dgsw.itdaserver.domain.animal.entity.Animal;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static kr.hs.dgsw.itdaserver.domain.animal.entity.QAnimal.animal;
import static kr.hs.dgsw.itdaserver.domain.animal.entity.QRescueInfo.rescueInfo;

@Repository
@RequiredArgsConstructor
public class AnimalQueryRepository {

    private final JPAQueryFactory queryFactory;

    public Page<Animal> findMatchingAnimals(SearchRequest request, Pageable pageable) {
        boolean needsRescueJoin = StringUtils.hasText(request.getOrgan())
                || StringUtils.hasText(request.getLocation())
                || StringUtils.hasText(request.getCenter());

        JPAQuery<Animal> contentQuery = queryFactory.selectFrom(animal);
        JPAQuery<Long> countQuery = queryFactory.select(animal.count()).from(animal);
        if (needsRescueJoin) {
            contentQuery.leftJoin(animal.rescueInfo, rescueInfo);
            countQuery.leftJoin(animal.rescueInfo, rescueInfo);
        }

        List<Animal> content = contentQuery
                .where(searchConditions(request))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(getOrderSpecifier(pageable))
                .fetch();
        countQuery.where(searchConditions(request));

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    private Predicate[] searchConditions(SearchRequest request) {
        return new Predicate[]{
                eqStatus(request.getStatus()),
                eqType(request.getType()),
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

    private BooleanExpression eqType(String animalType) {
        if (animalType == null || animalType.trim().isEmpty()) {
            return null;
        }
        return animal.upKind.eq(animalType);
    }

    private BooleanExpression eqStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        throw new IllegalArgumentException("현재 크롤링 데이터에는 status가 없어 상태 검색을 지원하지 않습니다.");
    }

    private BooleanExpression breedEq(String breed) {
        if (!StringUtils.hasText(breed)) return null;
        return animal.kindNm.eq(breed);
    }

    private BooleanExpression genderEq(String gender) {
        if (!StringUtils.hasText(gender) || "ANY".equalsIgnoreCase(gender)) return null;
        return animal.gender.eq(gender);
    }

    private NumberExpression<Integer> ageYears() {
        return Expressions.numberTemplate(Integer.class,
                "function('itda_animal_age', {0})", animal.age);
    }

    private BooleanExpression ageBetween(Integer minAge, Integer maxAge) {
        if (minAge == null && maxAge == null) return null;
        if (minAge != null && maxAge != null) return ageYears().between(minAge, maxAge);
        if (minAge != null) return ageYears().goe(minAge);
        return ageYears().loe(maxAge);
    }

    private BooleanExpression weightBetween(Double minWeight, Double maxWeight) {
        if (minWeight == null && maxWeight == null) return null;
        if (minWeight != null && maxWeight != null) return animal.weight.doubleValue().between(minWeight, maxWeight);
        if (minWeight != null) return animal.weight.doubleValue().goe(minWeight);
        return animal.weight.doubleValue().loe(maxWeight);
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

    private OrderSpecifier<?>[] getOrderSpecifier(Pageable pageable) {
        List<OrderSpecifier<?>> orders = new ArrayList<>();

        if (pageable.getSort().isEmpty()) {
            return new OrderSpecifier[]{new OrderSpecifier<>(Order.DESC, animal.id)};
        }

        for (Sort.Order order : pageable.getSort()) {
            Order direction = order.getDirection().isAscending() ? Order.ASC : Order.DESC;

            switch (order.getProperty()) {
                case "age":
                    orders.add(new OrderSpecifier<>(direction, ageYears()).nullsLast());
                    break;
                case "weight":
                    orders.add(new OrderSpecifier<>(direction, animal.weight).nullsLast());
                    break;
                case "breed":
                    orders.add(new OrderSpecifier<>(direction, animal.breed).nullsLast());
                    break;
                case "createdAt":
                default:
                    orders.add(new OrderSpecifier<>(direction, animal.id).nullsLast());
                    break;
            }
        }
        return orders.toArray(new OrderSpecifier[0]);
    }
}