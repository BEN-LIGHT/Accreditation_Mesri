package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.DonneeDynamiqueValeur;

import java.util.List;
import java.util.Optional;

@Repository
public interface DonneeDynamiqueValeurRepository extends JpaRepository<DonneeDynamiqueValeur, Long> {
    List<DonneeDynamiqueValeur> findByDemandeAccreditationIdDemandeAccreditationAndEstSupprimeFalse(Long idDemande);

    Optional<DonneeDynamiqueValeur> findByDemandeAccreditationIdDemandeAccreditationAndTemplateIdDonneeDynamiqueTemplate(
            Long idDemande, Long idTemplate);
}
