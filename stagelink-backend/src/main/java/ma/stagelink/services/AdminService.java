package ma.stagelink.services;

import lombok.RequiredArgsConstructor;
import ma.stagelink.dto.DashboardStatsDTO;
import ma.stagelink.dto.SoutenanceRequest;
import ma.stagelink.entities.Candidature;
import ma.stagelink.entities.Soutenance;
import ma.stagelink.enums.StatutCandidature;
import ma.stagelink.enums.TypeStage;
import ma.stagelink.exceptions.BusinessException;
import ma.stagelink.exceptions.ResourceNotFoundException;
import ma.stagelink.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service réservé à l'administration pédagogique :
 * - Planification des soutenances et saisie des notes
 * - Agrégation des statistiques globales pour les graphiques du tableau de bord
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final SoutenanceRepository soutenanceRepository;
    private final CandidatureRepository candidatureRepository;
    private final OffreRepository offreRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;

    public List<Candidature> getCandidaturesAcceptees() {
        return candidatureRepository.findByStatut(StatutCandidature.ACCEPTEE).stream()
                .filter(c -> !soutenanceRepository.existsByCandidatureId(c.getId()))
                .toList();
    }

    public List<Soutenance> getAllSoutenances() {
        return soutenanceRepository.findAll();
    }

    @Transactional
    public Soutenance planifierSoutenance(SoutenanceRequest request) {
        Candidature candidature = candidatureRepository.findById(request.getCandidatureId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable."));

        if (candidature.getStatut() != StatutCandidature.ACCEPTEE) {
            throw new BusinessException("Impossible de planifier une soutenance : la candidature n'est pas encore acceptée.");
        }

        if (soutenanceRepository.existsByCandidatureId(candidature.getId())) {
            throw new BusinessException("Une soutenance est déjà planifiée pour cette candidature.");
        }

        Soutenance soutenance = Soutenance.builder()
                .candidature(candidature)
                .dateSoutenance(request.getDateSoutenance())
                .salle(request.getSalle())
                .jury(request.getJury())
                .build();

        return soutenanceRepository.save(soutenance);
    }

    @Transactional
    public Soutenance attribuerNote(Long soutenanceId, Double noteFinale) {
        if (noteFinale == null || noteFinale < 0 || noteFinale > 20) {
            throw new BusinessException("La note finale doit être comprise entre 0 et 20.");
        }

        Soutenance soutenance = soutenanceRepository.findById(soutenanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Soutenance introuvable."));

        soutenance.setNoteFinale(noteFinale);
        return soutenanceRepository.save(soutenance);
    }

    public DashboardStatsDTO getGlobalStats() {
        List<Candidature> allCandidatures = candidatureRepository.findAll();
        Map<String, Long> parStatut = new HashMap<>();
        for (StatutCandidature statut : StatutCandidature.values()) {
            long count = allCandidatures.stream().filter(c -> c.getStatut() == statut).count();
            parStatut.put(statut.name(), count);
        }

        var allOffres = offreRepository.findAll();
        Map<String, Long> parType = new HashMap<>();
        for (TypeStage type : TypeStage.values()) {
            long count = allOffres.stream().filter(o -> o.getTypeStage() == type).count();
            parType.put(type.name(), count);
        }

        return DashboardStatsDTO.builder()
                .totalOffres(offreRepository.count())
                .totalCandidatures(candidatureRepository.count())
                .totalEtudiants(etudiantRepository.count())
                .totalEntreprises(entrepriseRepository.count())
                .totalSoutenances(soutenanceRepository.count())
                .candidaturesParStatut(parStatut)
                .offresParType(parType)
                .build();
    }
}
