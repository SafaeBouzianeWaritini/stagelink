package ma.stagelink.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ma.stagelink.enums.TypeStage;

import java.time.LocalDate;

@Data
public class OffreRequest {

    @NotBlank(message = "Le titre de l'offre est obligatoire")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    @NotBlank(message = "Les technologies requises sont obligatoires")
    private String technologies;

    @NotBlank(message = "La ville est obligatoire")
    private String ville;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 1, message = "La durée minimale est de 1 mois")
    private Integer dureeMois;

    @NotNull(message = "Le type de stage est obligatoire")
    private TypeStage typeStage;

    @Future(message = "La date d'expiration doit être dans le futur")
    private LocalDate dateExpiration;
}