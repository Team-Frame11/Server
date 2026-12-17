package kr.hs.dgsw.itdaserver.domain.user.entity;

import kr.hs.dgsw.itdaserver.domain.user.exception.SurveyRetakeUnavailableException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserSurveyTest {

    private static final Instant FIRST_COMPLETION = Instant.parse("2026-01-31T05:12:37Z");
    private static final Duration RETAKE_INTERVAL = Duration.ofHours(720);

    private final User user = new User("test@example.com", "hash", "tester", "테스터", null, null);

    @Test
    void 첫_검사를_완료하면_완료_시각과_추천_품종을_기록한다() {
        assertThat(user.isSurveyCompleteAt(FIRST_COMPLETION)).isFalse();
        assertThat(user.getSurveyCompletedAt()).isNull();

        user.completeSurvey("푸들", FIRST_COMPLETION);

        assertThat(user.isSurveyCompleteAt(FIRST_COMPLETION)).isTrue();
        assertThat(user.getSurveyCompletedAt()).isEqualTo(FIRST_COMPLETION);
        assertThat(user.getRecommendedBreed()).isEqualTo("푸들");
    }

    @Test
    void 재검사_가능_시각_직전에는_기존_결과를_보존한다() {
        user.completeSurvey("푸들", FIRST_COMPLETION);
        Instant beforeRetake = FIRST_COMPLETION.plus(RETAKE_INTERVAL).minusNanos(1);

        assertThat(user.isSurveyCompleteAt(beforeRetake)).isTrue();
        assertThatThrownBy(() -> user.completeSurvey("시바", beforeRetake))
                .isInstanceOf(SurveyRetakeUnavailableException.class);
        assertThat(user.getRecommendedBreed()).isEqualTo("푸들");
        assertThat(user.getSurveyCompletedAt()).isEqualTo(FIRST_COMPLETION);
    }

    @Test
    void 정확히_30일이_지나면_재검사를_허용하고_유효기간을_갱신한다() {
        user.completeSurvey("푸들", FIRST_COMPLETION);
        Instant retakeAt = FIRST_COMPLETION.plus(RETAKE_INTERVAL);

        assertThat(user.isSurveyCompleteAt(retakeAt)).isFalse();
        assertThat(user.getSurveyCompletedAt()).isEqualTo(FIRST_COMPLETION);
        user.completeSurvey("시바", retakeAt);

        assertThat(user.getSurveyCompletedAt()).isEqualTo(retakeAt);
        assertThat(user.getRecommendedBreed()).isEqualTo("시바");
        Instant nextRetake = retakeAt.plus(RETAKE_INTERVAL);
        assertThat(user.isSurveyCompleteAt(nextRetake.minusNanos(1))).isTrue();
        assertThat(user.isSurveyCompleteAt(nextRetake)).isFalse();
    }
}
