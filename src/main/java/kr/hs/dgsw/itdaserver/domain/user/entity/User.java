package kr.hs.dgsw.itdaserver.domain.user.entity;


import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@DynamicUpdate
@Getter
public class User {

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
    @Column(name = "is_check", nullable = false)
    private boolean isCheck = false;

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

    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean isCheck() {
        return isCheck;
    }

    public void completeSurvey() {
        this.isCheck = true;
    }

    public void updateRecommendedBreed(String breed) {
        this.recommendedBreed = breed;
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
