package ma.stagelink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CandidatureRequest {

    @NotNull(message = "L'identifiant de l'offre est obligatoire")
    private Long offreId;

    @NotBlank(message = "La lettre de motivation est obligatoire")
    private String lettreMotivation;
}