package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.ResultatDeliberation;

import java.util.Optional;

@Repository
public interface ResultatDeliberationRepository extends JpaRepository<ResultatDeliberation, Long> {

    boolean existsByDemandeAccreditationIdDemandeAccreditation(Long idDemande);

    Optional<ResultatDeliberation> findByDemandeAccreditationIdDemandeAccreditation(Long idDemande);
}
