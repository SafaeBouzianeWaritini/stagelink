package ma.stagelink.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    private long totalOffres;
    private long totalCandidatures;
    private long totalEtudiants;
    private long totalEntreprises;
    private long totalSoutenances;
    private Map<String, Long> candidaturesParStatut;
    private Map<String, Long> offresParType;
}
