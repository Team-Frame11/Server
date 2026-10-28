package kr.hs.dgsw.itdaserver.domain.user.entity;


import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@Getter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String passwordHash;

    private String username;

    private String name;

    private LocalDate birth;

    private String gender;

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

    public void changePassword(String encodedPassword) {
        this.passwordHash = encodedPassword;
    }
}
