package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.Promoteur;

import java.util.Optional;

@Repository
public interface PromoteurRepository extends JpaRepository<Promoteur, Long> {

    Optional<Promoteur> findByEmail(String email);
}
