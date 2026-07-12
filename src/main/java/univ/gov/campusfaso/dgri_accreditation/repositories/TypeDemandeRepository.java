package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;

@Repository
public interface TypeDemandeRepository extends JpaRepository<TypeDemande, Long> {
}
