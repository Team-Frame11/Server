package kr.hs.dgsw.itdaserver.domain.animal.repository.query;

import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.core.types.dsl.StringExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.LocalDate; // 🌟 추가
import java.util.ArrayList;
import java.util.List;

import static kr.hs.dgsw.itdaserver.domain.animal.entity.QAnimal.animal;
import static kr.hs.dgsw.itdaserver.domain.animal.entity.QRescueInfo.rescueInfo;

@Repository
@RequiredArgsConstructor
public class AnimalQueryRepository {

    private final JPAQueryFactory queryFactory;

    public List<String> findDistinctDogBreeds() {
        StringExpression breed = animal.kindNm.trim();

        return queryFactory.select(breed)
                .distinct()
                .from(animal)
                .where(
                        animal.upKind.eq("개"),
                        breed.isNotNull(),
                        breed.ne("")
                )
                .orderBy(breed.asc())
                .fetch();
    }

    public Page<SearchResponse> findMatchingAnimals(SearchRequest request, Pageable pageable) {
        boolean needsRescueJoin = StringUtils.hasText(request.getOrgan())
                || StringUtils.hasText(request.getCenter());

        JPAQuery<SearchResponse> contentQuery = queryFactory
                .select(Projections.constructor(SearchResponse.class,
                        animal.id,
                        animal.breed,
                        animal.photourl,
                        animal.gender,
                        animal.age,
                        animal.weight
                ))
                .from(animal);

        JPAQuery<Long> countQuery = queryFactory.select(animal.count()).from(animal);

        if (needsRescueJoin) {
            contentQuery.leftJoin(animal.rescueInfo, rescueInfo);
            countQuery.leftJoin(animal.rescueInfo, rescueInfo);
        }

        List<SearchResponse> content = contentQuery
                .where(searchConditions(request))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(getOrderSpecifier(pageable))
                .fetch();

        countQuery.where(searchConditions(request));

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    public Page<SearchResponse> findFallbackAnimals(SearchRequest request, Pageable pageable) {
        SearchRequest fallbackRequest = SearchRequest.builder()
                .organ(request.getOrgan())
                .gender(request.getGender())
                .minAge(request.getMinAge())
                .maxAge(request.getMaxAge())
                .minWeight(request.getMinWeight())
                .maxWeight(request.getMaxWeight())
                .build();

        return findMatchingAnimals(fallbackRequest, pageable);
    }

    private Predicate[] searchConditions(SearchRequest request) {
        return new Predicate[]{
                stateContains(request.getState()),
                organContains(request.getOrgan()),
                breedContains(request.getBreed()),
                centerContains(request.getCenter()),
                genderEq(request.getGender()),
                ageBetween(request.getMinAge(), request.getMaxAge()),
                weightBetween(request.getMinWeight(), request.getMaxWeight())
        };
    }

    private BooleanExpression stateContains(String state) {
        if (!StringUtils.hasText(state)) return null;
        return animal.state.contains(state);
    }

    private BooleanExpression centerContains(String center) {
        if (!StringUtils.hasText(center)) return null;
        return rescueInfo.center.contains(center);
    }

    private BooleanExpression organContains(String organ) {
        if (!StringUtils.hasText(organ)) return null;
        return rescueInfo.organ.contains(organ);
    }

    private BooleanExpression breedContains(String breed) {
        if (!StringUtils.hasText(breed)) return null;
        return animal.kindNm.contains(breed);
    }

    private BooleanExpression genderEq(String gender) {
        if (!StringUtils.hasText(gender) || "ANY".equalsIgnoreCase(gender)) return null;
        return animal.gender.eq(gender);
    }

    private NumberExpression<Integer> ageYears() {
        int currentYear = LocalDate.now().getYear();
        NumberExpression<Integer> birthYear = animal.age.substring(0, 4).castToNum(Integer.class);
        return Expressions.asNumber(currentYear).subtract(birthYear);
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