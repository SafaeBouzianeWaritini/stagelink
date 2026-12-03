package ma.stagelink.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import lombok.*;
import ma.stagelink.enums.TypeStage;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une offre de stage publiée par une entreprise.
 */
@Entity
@Table(name = "offres")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(nullable = false)
    private String technologies; // Ex: "Java, Spring Boot, Angular, MySQL"

    @Column(nullable = false)
    private String ville;

    private Integer dureeMois;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeStage typeStage;

    private LocalDate dateExpiration;

    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime datePublication;

    // Relation N-1 : Plusieurs offres appartiennent à une même entreprise
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entreprise_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Entreprise entreprise;

    // Relation 1-N : Une offre reçoit plusieurs candidatures
    @OneToMany(mappedBy = "offre", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Candidature> candidatures = new ArrayList<>();
}
