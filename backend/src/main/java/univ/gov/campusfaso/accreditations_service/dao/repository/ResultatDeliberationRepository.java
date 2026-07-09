package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.ResultatDeliberation;

import java.util.Optional;

@Repository
public interface ResultatDeliberationRepository extends JpaRepository<ResultatDeliberation, Long> {

    boolean existsByDemandeAccreditationIdDemandeAccreditation(Long idDemande);

    Optional<ResultatDeliberation> findByDemandeAccreditationIdDemandeAccreditation(Long idDemande);
}
