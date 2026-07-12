package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;

import java.util.Optional;

@Repository
public interface PromoteurRepository extends JpaRepository<Promoteur, Long> {

    Optional<Promoteur> findByEmail(String email);
}
