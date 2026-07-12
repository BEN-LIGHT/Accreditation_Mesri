package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.Arrete;

import java.util.Optional;

@Repository
public interface ArreteRepository extends JpaRepository<Arrete, Long> {

    Optional<Arrete> findByNumeroArrete(String numeroArrete);

    Optional<Arrete> findByDemandeAccreditationIdDemandeAccreditation(Long idDemande);
}
