package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.RenouvellementDemande;

import java.util.List;

@Repository
public interface RenouvellementDemandeRepository extends JpaRepository<RenouvellementDemande, Long> {
    List<RenouvellementDemande> findByDemandeAccreditationIdDemandeAccreditationOrderByDateRenouvellementDesc(Long idDemande);
}
