package ma.stagelink.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entité gérée par l'administrateur pour planifier la soutenance d'un stage/PFE validé.
 */
@Entity
@Table(name = "soutenances")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Soutenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateSoutenance;

    @Column(nullable = false)
    private String salle;

    @Column(nullable = false)
    private String jury; // Ex: "Pr. Alami, Pr. Bennani"

    private Double noteFinale;

    @OneToOne
    @JoinColumn(name = "candidature_id", nullable = false, unique = true)
    private Candidature candidature;
    
    @JsonProperty("etudiantNomComplet")
    public String getEtudiantNomComplet() {
        if (this.candidature != null && this.candidature.getEtudiant() != null) {
            String prenom = this.candidature.getEtudiant().getPrenom();
            String nom = this.candidature.getEtudiant().getNom();
            String full = ((prenom != null ? prenom : "") + " " + (nom != null ? nom : "")).trim();
            return full.isEmpty() ? null : full;
        }
        return null;
    }

    @JsonProperty("offreTitre")
    public String getOffreTitre() {
        if (this.candidature != null && this.candidature.getOffre() != null) {
            return this.candidature.getOffre().getTitre();
        }
        return null;
    }
}
