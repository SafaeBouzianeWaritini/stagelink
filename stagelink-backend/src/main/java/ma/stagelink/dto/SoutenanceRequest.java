package ma.stagelink.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SoutenanceRequest {

    @NotNull(message = "L'identifiant de la candidature est obligatoire")
    private Long candidatureId;

    @NotNull(message = "La date de soutenance est obligatoire")
    @Future(message = "La soutenance doit être planifiée dans le futur")
    private LocalDateTime dateSoutenance;

    @NotBlank(message = "La salle est obligatoire")
    private String salle;

    @NotBlank(message = "La composition du jury est obligatoire")
    private String jury;
}
