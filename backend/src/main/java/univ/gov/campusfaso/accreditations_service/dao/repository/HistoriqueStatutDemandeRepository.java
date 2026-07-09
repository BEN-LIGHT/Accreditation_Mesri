package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.HistoriqueStatutDemande;

import java.util.List;

@Repository
public interface HistoriqueStatutDemandeRepository extends JpaRepository<HistoriqueStatutDemande, Long> {

    List<HistoriqueStatutDemande> findByDemandeAccreditationIdDemandeAccreditationOrderByDateChangementDesc(Long idDemande);
}
