package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriquePaiement;

import java.util.List;

@Repository
public interface HistoriquePaiementRepository extends JpaRepository<HistoriquePaiement, Long> {

    List<HistoriquePaiement> findByPaiementDemandeAccreditationIdDemandeAccreditationOrderByDateChangementDesc(Long idDemande);
}
