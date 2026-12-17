package kr.hs.dgsw.itdaserver.domain.user.entity;


import jakarta.persistence.*;
import kr.hs.dgsw.itdaserver.domain.user.exception.SurveyRetakeUnavailableException;
import lombok.AccessLevel;
import lombok.Getter;
import org.hibernate.annotations.DynamicUpdate;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "users")
@DynamicUpdate
@Getter
public class User {

    private static final Duration SURVEY_VALIDITY = Duration.ofDays(30);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String passwordHash;

    private String username;

    private String name;

    @Column(length = 2048)
    private String profileImageUrl;

    private LocalDate birth;

    private String gender;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Getter(AccessLevel.NONE)
    @Column(name = "is_check", nullable = false)
    private boolean isCheck = false;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(name = "survey_completed_at")
    private Instant surveyCompletedAt;

    @Getter(AccessLevel.NONE)
    @Column(name = "survey_expires_at")
    private Instant surveyExpiresAt;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(name = "recommended_breed", length = 255)
    private String recommendedBreed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.USER;

    protected User() {

    }

    public User(String email, String passwordHash, String username, String name, LocalDate birth, String gender) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.username = username;
        this.name = name;
        this.birth = birth;
        this.gender = gender;
    }

    public boolean isSurveyCompleteAt(Instant now) {
        return isCheck && surveyExpiresAt != null && surveyExpiresAt.isAfter(now);
    }

    public void completeSurvey(String breed, Instant now) {
        if (isSurveyCompleteAt(now)) {
            throw new SurveyRetakeUnavailableException();
        }
        this.recommendedBreed = breed;
        this.isCheck = true;
        this.surveyCompletedAt = now;
        this.surveyExpiresAt = now.plus(SURVEY_VALIDITY);
    }

    // 테스트 계정이 설문을 다시 할 수 있도록 설문 완료 여부를 되돌린다.
    public void resetSurveyCheck() {
        this.isCheck = false;
    }

    public void changeProfileImage(String url) {
        this.profileImageUrl = url;
    }

    public void updateProfile(String name, String username, LocalDate birth, String gender) {
        this.name = name;
        this.username = username;
        this.birth = birth;
        this.gender = gender;
    }

    public void changePassword(String encodedPassword) {
        this.passwordHash = encodedPassword;
    }
}
