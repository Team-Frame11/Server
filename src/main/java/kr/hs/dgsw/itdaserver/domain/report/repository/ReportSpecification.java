package kr.hs.dgsw.itdaserver.domain.report.repository;

import jakarta.persistence.criteria.Predicate;
import kr.hs.dgsw.itdaserver.domain.post.dto.response.ReportResponse;
import kr.hs.dgsw.itdaserver.domain.report.entity.Report;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReportSpecification {

    private static final Pattern PERIOD_PATTERN = Pattern.compile("(\\d+)([dwmy])");

    private ReportSpecification() {
    }

    public static Specification<Report> search(ReportResponse condition) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            LocalDateTime start = periodStart(condition.period());
            if (start != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), start));
            }

            if (hasText(condition.location())) {
                predicates.add(cb.like(cb.lower(root.get("location")), contains(condition.location())));
            }

            if (hasText(condition.breed())) {
                predicates.add(cb.like(cb.lower(root.get("breed")), contains(condition.breed())));
            }

            if (hasText(condition.search())) {
                String keyword = contains(condition.search());
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("content")), keyword),
                        cb.like(cb.lower(root.get("comment")), keyword),
                        cb.like(cb.lower(root.get("breed")), keyword),
                        cb.like(cb.lower(root.get("location")), keyword),
                        cb.like(cb.lower(root.get("color")), keyword)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static LocalDateTime periodStart(String period) {
        if (!hasText(period)) {
            return null;
        }
        Matcher matcher = PERIOD_PATTERN.matcher(period.trim().toLowerCase());
        if (!matcher.matches()) {
            return null;
        }
        long amount = Long.parseLong(matcher.group(1));
        LocalDateTime now = LocalDateTime.now();
        return switch (matcher.group(2)) {
            case "d" -> now.minusDays(amount);
            case "w" -> now.minusWeeks(amount);
            case "m" -> now.minusMonths(amount);
            case "y" -> now.minusYears(amount);
            default -> null;
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String contains(String value) {
        return "%" + value.trim().toLowerCase() + "%";
    }
}
