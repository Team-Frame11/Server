package kr.hs.dgsw.itdaserver.domain.animal.repository.query;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.StringExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.request.SearchRequest;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.SearchResponse;
import kr.hs.dgsw.itdaserver.domain.animal.search.dto.response.ShelterResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import static kr.hs.dgsw.itdaserver.domain.animal.entity.QAnimal.animal;
import static kr.hs.dgsw.itdaserver.domain.animal.entity.QRescueInfo.rescueInfo;

@Repository
@RequiredArgsConstructor
public class AnimalQueryRepository {

    private static final ZoneId SEARCH_ZONE = ZoneId.of("Asia/Seoul");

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

    public List<ShelterResponse> findSheltersWithProtectedAnimals() {
        StringExpression name = rescueInfo.center.trim();
        StringExpression phone = Expressions.stringTemplate(
                "nullif(nullif({0}, ''), '정보 없음')", rescueInfo.centernumber.trim());

        return queryFactory.select(Projections.constructor(ShelterResponse.class,
                        name, rescueInfo.centerAddress.max(), phone))
                .from(animal)
                .join(animal.rescueInfo, rescueInfo)
                .where(animal.state.eq("보호중"), name.notIn("", "정보 없음"))
                .groupBy(name, phone)
                .orderBy(name.asc(), phone.asc())
                .fetch();
    }

    public Page<SearchResponse> findAnimals(SearchRequest request, Pageable pageable) {
        boolean filterByRescueInfo = StringUtils.hasText(request.getOrgan())
                || StringUtils.hasText(request.getCenter());
        Predicate[] conditions = searchConditions(request);

        JPAQuery<SearchResponse> contentQuery = queryFactory
                .select(Projections.constructor(SearchResponse.class,
                        animal.id,
                        animal.breed,
                        animal.photourl,
                        animal.gender,
                        animal.age,
                        animal.weight,
                        animal.upKind,
                        animal.state,
                        rescueInfo.location,
                        rescueInfo.center,
                        rescueInfo.number
                ))
                .from(animal)
                .leftJoin(animal.rescueInfo, rescueInfo);

        if (pageable.isPaged()) {
            contentQuery.offset(pageable.getOffset()).limit(pageable.getPageSize());
        }

        List<SearchResponse> content = contentQuery
                .where(conditions)
                .orderBy(getOrderSpecifier(pageable))
                .fetch();

        return PageableExecutionUtils.getPage(content, pageable, () -> {
            JPAQuery<Long> countQuery = queryFactory.select(animal.count()).from(animal);
            if (filterByRescueInfo) {
                countQuery.leftJoin(animal.rescueInfo, rescueInfo);
            }
            Long total = countQuery.where(conditions).fetchOne();
            return total == null ? 0L : total;
        });
    }

    private Predicate[] searchConditions(SearchRequest request) {
        return new Predicate[]{
                typeEq(request.getType()),
                stateContains(request.getState()),
                organContains(request.getOrgan()),
                breedContains(request.getBreed()),
                centerContains(request.getCenter()),
                genderCondition(request.getGender()),
                recentNotice(request.getRecentDays())
        };
    }

    private BooleanExpression typeEq(String type) {
        if (!StringUtils.hasText(type)) return null;
        return animal.upKind.eq(type.trim());
    }

    private BooleanExpression stateContains(String state) {
        if (!StringUtils.hasText(state)) return null;
        return animal.state.contains(state.trim());
    }

    private BooleanExpression centerContains(String center) {
        if (!StringUtils.hasText(center)) return null;
        return rescueInfo.center.contains(center.trim());
    }

    private BooleanExpression organContains(String organ) {
        if (!StringUtils.hasText(organ)) return null;
        return rescueInfo.organ.contains(organ.trim());
    }

    private BooleanExpression breedContains(String breed) {
        if (!StringUtils.hasText(breed)) return null;
        return animal.kindNm.contains(breed.trim());
    }

    private BooleanExpression genderCondition(String gender) {
        if (!StringUtils.hasText(gender)) return null;
        String normalized = gender.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ANY" -> null;
            case "중성화" -> throw new IllegalArgumentException("성별에는 암컷, 수컷, 미상 또는 ANY를 입력해 주세요.");
            case "F", "암컷" -> animal.gender.in("F", "암컷");
            case "M", "수컷" -> animal.gender.in("M", "수컷");
            case "Q", "미상" -> animal.gender.in("Q", "미상");
            default -> animal.gender.eq(gender.trim());
        };
    }

    private BooleanExpression recentNotice(Integer recentDays) {
        if (recentDays == null) {
            return null;
        }
        if (recentDays < 1 || recentDays > 365) {
            throw new IllegalArgumentException("최근 검색 기간은 1일 이상 365일 이하여야 합니다.");
        }
        LocalDate today = LocalDate.now(SEARCH_ZONE);
        return animal.noticeStartDate.between(today.minusDays(recentDays - 1L), today);
    }

    private OrderSpecifier<?>[] getOrderSpecifier(Pageable pageable) {
        Sort.Order order = pageable.getSort().getOrderFor("noticeStartDate");
        if (order == null) {
            order = pageable.getSort().getOrderFor("createdAt");
        }
        if (order != null && order.isAscending()) {
            return new OrderSpecifier<?>[]{animal.noticeStartDate.asc().nullsLast(), animal.id.asc()};
        }
        return new OrderSpecifier<?>[]{animal.noticeStartDate.desc().nullsLast(), animal.id.desc()};
    }
}
