package ma.stagelink.repositories;

import ma.stagelink.entities.Offre;
import ma.stagelink.enums.TypeStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OffreRepository extends JpaRepository<Offre, Long> {

    List<Offre> findByActiveTrueOrderByDatePublicationDesc();

    List<Offre> findByEntrepriseId(Long entrepriseId);

    // Recherche simple par type de stage si besoin
    List<Offre> findByActiveTrueAndTypeStage(TypeStage typeStage);
}
