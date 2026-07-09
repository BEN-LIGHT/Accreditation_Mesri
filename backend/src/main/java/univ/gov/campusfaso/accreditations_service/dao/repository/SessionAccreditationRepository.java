package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.SessionAccreditation;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EEtatSession;

import java.util.Optional;

@Repository
public interface SessionAccreditationRepository extends JpaRepository<SessionAccreditation, Long> {

	/**
	 * Session la plus récente (plus grand id) dans un état métier donné
	 * (OUVERT/FERME) et non supprimée (statut "ACTIF"). Sert à rattacher
	 * chaque nouveau dépôt à LA session courante — jamais à une session déjà
	 * fermée, ni à une session supprimée.
	 */
	Optional<SessionAccreditation> findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(
			EEtatSession etatSession, String libStatut);
}
