package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.DonneeDynamiqueTemplate;

import java.util.List;

@Repository
public interface DonneeDynamiqueTemplateRepository extends JpaRepository<DonneeDynamiqueTemplate, Long> {
    List<DonneeDynamiqueTemplate> findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(Long idTypeDemande);
}
