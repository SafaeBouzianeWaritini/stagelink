package ma.stagelink.services;

import lombok.RequiredArgsConstructor;
import ma.stagelink.entities.Candidature;
import ma.stagelink.entities.Entreprise;
import ma.stagelink.entities.Etudiant;
import ma.stagelink.entities.Offre;
import ma.stagelink.enums.StatutCandidature;
import ma.stagelink.exceptions.BusinessException;
import ma.stagelink.exceptions.ResourceNotFoundException;
import ma.stagelink.repositories.CandidatureRepository;
import ma.stagelink.repositories.EntrepriseRepository;
import ma.stagelink.repositories.EtudiantRepository;
import ma.stagelink.repositories.OffreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service gérant le processus de candidature des étudiants et la sélection par les entreprises.
 */
@Service
@RequiredArgsConstructor
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final EtudiantRepository etudiantRepository;
    private final OffreRepository offreRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public Candidature postuler(Long offreId, String lettreMotivation, MultipartFile cvFile, String etudiantEmail) {
        Etudiant etudiant = etudiantRepository.findByEmail(etudiantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant non trouvé."));

        Offre offre = offreRepository.findById(offreId)
                .orElseThrow(() -> new ResourceNotFoundException("Offre introuvable."));

        if (!offre.isActive()) {
            throw new BusinessException("Cette offre est clôturée et n'accepte plus de candidatures.");
        }

        if (candidatureRepository.existsByEtudiantIdAndOffreId(etudiant.getId(), offre.getId())) {
            throw new BusinessException("Vous avez déjà postulé à cette offre.");
        }

        // Enregistrement du CV PDF si fourni (ou réutilisation du CV existant)
        if (cvFile != null && !cvFile.isEmpty()) {
            String storedFileName = fileStorageService.storePdfFile(cvFile);
            etudiant.setCvPath(storedFileName);
            etudiantRepository.save(etudiant);
        } else if (etudiant.getCvPath() == null || etudiant.getCvPath().isBlank()) {
            throw new BusinessException("Veuillez joindre votre CV au format PDF.");
        }

        Candidature candidature = Candidature.builder()
                .etudiant(etudiant)
                .offre(offre)
                .lettreMotivation(lettreMotivation)
                .statut(StatutCandidature.EN_ATTENTE)
                .build();

        return candidatureRepository.save(candidature);
    }

    public List<Candidature> getMesCandidatures(String etudiantEmail) {
        Etudiant etudiant = etudiantRepository.findByEmail(etudiantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant non trouvé."));
        return candidatureRepository.findByEtudiantIdOrderByDatePostulationDesc(etudiant.getId());
    }

    public List<Candidature> getCandidaturesRecuesEntreprise(String entrepriseEmail) {
        Entreprise entreprise = entrepriseRepository.findByEmail(entrepriseEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise non trouvée."));
        return candidatureRepository.findByOffreEntrepriseIdOrderByDatePostulationDesc(entreprise.getId());
    }

    @Transactional
    public Candidature updateStatut(Long candidatureId, StatutCandidature nouveauStatut, String entrepriseEmail) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable."));

        if (!candidature.getOffre().getEntreprise().getEmail().equals(entrepriseEmail)) {
            throw new BusinessException("Vous n'êtes pas autorisé à modifier cette candidature.");
        }

        candidature.setStatut(nouveauStatut);
        return candidatureRepository.save(candidature);
    }
}