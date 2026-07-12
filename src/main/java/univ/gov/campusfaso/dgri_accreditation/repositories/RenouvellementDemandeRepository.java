package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.RenouvellementDemande;

import java.util.List;

@Repository
public interface RenouvellementDemandeRepository extends JpaRepository<RenouvellementDemande, Long> {
    List<RenouvellementDemande> findByDemandeAccreditationIdDemandeAccreditationOrderByDateRenouvellementDesc(Long idDemande);
}
