package ma.stagelink.repositories;

import ma.stagelink.entities.Candidature;
import ma.stagelink.enums.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    
    // Vérifie si l'étudiant a déjà postulé à cette offre
    boolean existsByEtudiantIdAndOffreId(Long etudiantId, Long offreId);
    
    // Historique des candidatures d'un étudiant
    List<Candidature> findByEtudiantIdOrderByDatePostulationDesc(Long etudiantId);
    
    // Candidatures reçues pour une offre donnée
    List<Candidature> findByOffreIdOrderByDatePostulationDesc(Long offreId);
    
    // Toutes les candidatures reçues par toutes les offres d'une entreprise
    List<Candidature> findByOffreEntrepriseIdOrderByDatePostulationDesc(Long entrepriseId);
    
    // Filtrer par statut (ex: pour l'admin qui planifie les soutenances des candidatures ACCEPTEE)
    List<Candidature> findByStatut(StatutCandidature statut);
}
