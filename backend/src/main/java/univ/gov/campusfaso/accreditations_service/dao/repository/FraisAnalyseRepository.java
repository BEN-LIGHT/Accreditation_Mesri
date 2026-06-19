package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.FraisAnalyse;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface FraisAnalyseRepository extends JpaRepository<FraisAnalyse, Long> {

    /**
     * Retourne le tarif en vigueur pour un type de demande à une date donnée :
     * c'est la ligne dont 'date_entree_vigueur' est la plus récente parmi
     * celles antérieures ou égales à la date demandée.
     */
    Optional<FraisAnalyse> findTopByTypeDemandeIdTypeDemandeAndDateEntreeVigueurLessThanEqualOrderByDateEntreeVigueurDesc(
            Long idTypeDemande, LocalDate date);
}
