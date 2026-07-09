package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.JournalAudit;

import java.util.List;

@Repository
public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {

    /** Audit d'une entité particulière (ex : historique d'une demande). */
    List<JournalAudit> findByEntiteAndEntiteIdOrderByDateActionDesc(String entite, Long entiteId);
}
