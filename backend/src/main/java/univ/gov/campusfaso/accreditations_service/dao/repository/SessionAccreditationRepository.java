package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.SessionAccreditation;

@Repository
public interface SessionAccreditationRepository extends JpaRepository<SessionAccreditation, Long> {
	@Query("SELECT s FROM SessionAccreditation s WHERE s.statut.libStatut = :statut AND s.idSession = (SELECT MAX(s2.idSession) FROM SessionAccreditation s2 WHERE s2.statut.libStatut = :statut)")
	SessionAccreditation findLatestSession(@Param("statut") String statut);
	
}
