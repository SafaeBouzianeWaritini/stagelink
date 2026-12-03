package ma.stagelink.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Entité représentant un administrateur pédagogique (responsable des stages/PFE).
 */
@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@SuperBuilder
public class Admin extends Utilisateur {

    private String departement;
}
