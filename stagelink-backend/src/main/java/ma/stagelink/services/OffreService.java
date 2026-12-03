package ma.stagelink.services;

import lombok.RequiredArgsConstructor;
import ma.stagelink.dto.OffreRequest;
import ma.stagelink.entities.Entreprise;
import ma.stagelink.entities.Offre;
import ma.stagelink.enums.TypeStage;
import ma.stagelink.exceptions.BusinessException;
import ma.stagelink.exceptions.ResourceNotFoundException;
import ma.stagelink.repositories.EntrepriseRepository;
import ma.stagelink.repositories.OffreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service métier gérant les offres de stage publiées par les entreprises.
 */
@Service
@RequiredArgsConstructor
public class OffreService {

    private final OffreRepository offreRepository;
    private final EntrepriseRepository entrepriseRepository;

    @Transactional
    public Offre createOffre(OffreRequest request, String entrepriseEmail) {
        Entreprise entreprise = entrepriseRepository.findByEmail(entrepriseEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise non trouvée."));

        Offre offre = Offre.builder()
                .titre(request.getTitre())
                .description(request.getDescription())
                .technologies(request.getTechnologies())
                .ville(request.getVille())
                .dureeMois(request.getDureeMois())
                .typeStage(request.getTypeStage())
                .dateExpiration(request.getDateExpiration())
                .active(true)
                .entreprise(entreprise)
                .build();

        return offreRepository.save(offre);
    }

    public List<Offre> getAllActiveOffres() {
        return offreRepository.findByActiveTrueOrderByDatePublicationDesc();
    }

    public List<Offre> searchOffres(String keyword, String ville, TypeStage typeStage) {
        List<Offre> allOffres = offreRepository.findByActiveTrueOrderByDatePublicationDesc();
        
        return allOffres.stream().filter(offre -> {
            boolean matchKeyword = (keyword == null || keyword.isBlank()) ||
                (offre.getTitre() != null && offre.getTitre().toLowerCase().contains(keyword.toLowerCase())) ||
                (offre.getTechnologies() != null && offre.getTechnologies().toLowerCase().contains(keyword.toLowerCase()));
                
            boolean matchVille = (ville == null || ville.isBlank()) ||
                (offre.getVille() != null && offre.getVille().toLowerCase().contains(ville.toLowerCase()));
                
            boolean matchType = (typeStage == null) || 
                (offre.getTypeStage() == typeStage);
                
            return matchKeyword && matchVille && matchType;
        }).toList();
    }

    public Offre getOffreById(Long id) {
        return offreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offre introuvable avec l'ID : " + id));
    }

    public List<Offre> getOffresByEntreprise(String entrepriseEmail) {
        Entreprise entreprise = entrepriseRepository.findByEmail(entrepriseEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise non trouvée."));
        
        // Utilisation de findByEntrepriseId
        return offreRepository.findByEntrepriseId(entreprise.getId());
    }

    @Transactional
    public Offre toggleStatut(Long id, String entrepriseEmail) {
        Offre offre = getOffreById(id);

        if (!offre.getEntreprise().getEmail().equals(entrepriseEmail)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Cette offre n'appartient pas à votre entreprise.");
        }

        offre.setActive(!offre.isActive());
        return offreRepository.save(offre);
    }

    @Transactional
    public void deleteOffre(Long offreId, String entrepriseEmail) {
        Offre offre = getOffreById(offreId);
        if (!offre.getEntreprise().getEmail().equals(entrepriseEmail)) {
            throw new BusinessException("Vous n'êtes pas autorisé à supprimer cette offre.");
        }
        
        // candidatureRepository.deleteAll(candidatureRepository.findByOffreId(offreId));
        offreRepository.delete(offre);
    }
}