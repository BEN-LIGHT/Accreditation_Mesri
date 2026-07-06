package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.HistoriquePaiement;

import java.util.List;

@Repository
public interface HistoriquePaiementRepository extends JpaRepository<HistoriquePaiement, Long> {

    List<HistoriquePaiement> findByPaiementDemandeAccreditationIdDemandeAccreditationOrderByDateChangementDesc(Long idDemande);
}
