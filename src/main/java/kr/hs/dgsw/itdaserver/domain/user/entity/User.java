package kr.hs.dgsw.itdaserver.domain.user.entity;


import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    private String email;
    @Getter
    private String passwordHash;

    protected User() {

    }

    public User(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getEmail(){
        return email;
    }
}
