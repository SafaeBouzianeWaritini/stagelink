package ma.stagelink.repositories;

import ma.stagelink.entities.Soutenance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SoutenanceRepository extends JpaRepository<Soutenance, Long> {
    Optional<Soutenance> findByCandidatureId(Long candidatureId);
    boolean existsByCandidatureId(Long candidatureId);
}
