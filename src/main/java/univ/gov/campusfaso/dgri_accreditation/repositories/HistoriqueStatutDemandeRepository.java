package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriqueStatutDemande;

import java.util.List;

@Repository
public interface HistoriqueStatutDemandeRepository extends JpaRepository<HistoriqueStatutDemande, Long> {

    List<HistoriqueStatutDemande> findByDemandeAccreditationIdDemandeAccreditationOrderByDateChangementDesc(Long idDemande);
}
