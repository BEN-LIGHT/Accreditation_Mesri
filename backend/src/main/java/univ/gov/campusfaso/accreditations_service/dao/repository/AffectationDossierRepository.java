package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.AffectationDossier;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutAffectation;

import java.util.List;

@Repository
public interface AffectationDossierRepository extends JpaRepository<AffectationDossier, Long> {

    List<AffectationDossier> findByCommissaireExpertIdOrderByDateAffectationDesc(Long idCommissaire);

    List<AffectationDossier> findByDemandeAccreditationIdDemandeAccreditation(Long idDemande);

    long countByCommissaireExpertIdAndStatutAffectation(Long idCommissaire, EStatutAffectation statutAffectation);

    long countByCommissaireExpertId(Long idCommissaire);
}
