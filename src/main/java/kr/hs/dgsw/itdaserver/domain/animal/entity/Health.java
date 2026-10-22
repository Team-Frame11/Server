package kr.hs.dgsw.itdaserver.domain.animal.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "health")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Health {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_id", nullable = false,unique = true)
    private Animal animal;

    @Column
    private String heart;
    private String parvo;
    private String corona;
    private String canine;

    @Builder
    public Health(Animal animal, String heart, String parvo, String corona, String canine){
        this.animal = animal;
        this.heart = heart;
        this.parvo = parvo;
        this.corona = corona;
        this.canine = canine;
    }
}
