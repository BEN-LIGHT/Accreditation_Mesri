package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.CritereEligibilite;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CritereEligibiliteRepository extends JpaRepository<CritereEligibilite, Long> {

    /** Critères actifs pour un type de demande, en vigueur à la date donnée. */
    List<CritereEligibilite> findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
            Long idTypeDemande, LocalDate date);
}
