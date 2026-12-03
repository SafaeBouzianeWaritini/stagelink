package ma.stagelink.entities;

import jakarta.persistence.*;

import lombok.*;
import ma.stagelink.enums.StatutCandidature;
import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

/**
 * Entité d'association entre un Etudiant et une Offre de stage.
 * Contrainte d'unicité : un étudiant ne peut postuler qu'une seule fois à une même offre.
 */
@Entity
@Table(
    name = "candidatures",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"etudiant_id", "offre_id"})
    }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String lettreMotivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutCandidature statut = StatutCandidature.EN_ATTENTE;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime datePostulation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "etudiant_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "candidatures", "motDePasse"})
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "offre_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "candidatures"})
    private Offre offre;

    @OneToOne(mappedBy = "candidature", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "candidature"})
    private Soutenance soutenance;
}