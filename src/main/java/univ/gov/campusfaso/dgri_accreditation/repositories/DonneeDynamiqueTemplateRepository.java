package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.DonneeDynamiqueTemplate;

import java.util.List;

@Repository
public interface DonneeDynamiqueTemplateRepository extends JpaRepository<DonneeDynamiqueTemplate, Long> {
    List<DonneeDynamiqueTemplate> findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(Long idTypeDemande);
}
