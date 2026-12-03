package ma.stagelink.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un étudiant candidat aux offres de stage.
 */
@Entity
@Table(name = "etudiants")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@SuperBuilder
public class Etudiant extends Utilisateur {

    @Column(nullable = false)
    private String filiere;

    @Column(nullable = false)
    private String niveauEtude; // Ex: 3ème année, Cycle Ingénieur, Master

    private String telephone;

    private String cvPath; // Chemin relatif du fichier PDF stocké sur le serveur

    // Relation 1-N : Un étudiant peut soumettre plusieurs candidatures
    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // Évite les boucles infinies lors de la sérialisation JSON
    @Builder.Default
    private List<Candidature> candidatures = new ArrayList<>();
}