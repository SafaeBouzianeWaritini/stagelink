package ma.stagelink.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une entreprise recruteuse proposant des stages.
 */
@Entity
@Table(name = "entreprises")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@SuperBuilder
public class Entreprise extends Utilisateur {

    @Column(nullable = false)
    private String nomEntreprise;

    @Column(nullable = false)
    private String secteurActivite;

    private String adresse;

    private String siteWeb;

    // Relation 1-N : Une entreprise publie plusieurs offres de stage
    @OneToMany(mappedBy = "entreprise", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Offre> offres = new ArrayList<>();
}
