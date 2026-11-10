package kr.hs.dgsw.itdaserver.domain.animal.search.validation;

public final class SearchRangeValidator {

    private SearchRangeValidator() {
    }

    public static void validate(Integer minAge, Integer maxAge, Double minWeight, Double maxWeight) {
        if ((minAge != null && minAge < 0) || (maxAge != null && maxAge < 0)) {
            throw new IllegalArgumentException("나이는 0 이상이어야 합니다.");
        }
        if (minAge != null && maxAge != null && minAge > maxAge) {
            throw new IllegalArgumentException("최소 나이는 최대 나이보다 클 수 없습니다.");
        }
        if (invalidWeight(minWeight) || invalidWeight(maxWeight)) {
            throw new IllegalArgumentException("체중은 0 이상의 유한한 숫자여야 합니다.");
        }
        if (minWeight != null && maxWeight != null && minWeight > maxWeight) {
            throw new IllegalArgumentException("최소 체중은 최대 체중보다 클 수 없습니다.");
        }
    }

    private static boolean invalidWeight(Double weight) {
        return weight != null && (!Double.isFinite(weight) || weight < 0);
    }
}
