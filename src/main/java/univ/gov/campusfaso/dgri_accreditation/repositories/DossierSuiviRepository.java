package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.DossierSuivi;

@Repository
public interface DossierSuiviRepository extends JpaRepository<DossierSuivi, Long> {
}
