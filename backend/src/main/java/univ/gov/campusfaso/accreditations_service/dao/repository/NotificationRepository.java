package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.Notification;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /** 20 dernières notifications du promoteur (par email). */
    List<Notification> findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc(String email);

    /** Nombre de notifications non lues du promoteur. */
    long countByDemandeAccreditation_Promoteur_EmailAndLuFalse(String email);

    /**
     * 20 dernières notifications destinées aux agents (canal = 'AGENT' ou NULL
     * pour couvrir les anciennes notifications sans canal).
     */
    @Query(value = "SELECT n FROM Notification n " +
            "WHERE n.canal LIKE 'AGENT%' OR n.canal IS NULL " +
            "ORDER BY n.dateEnvoi DESC")
    List<Notification> findTop20AgentOrderByDateEnvoiDesc();

    /** Nombre de notifications agent non lues. */
    @Query("SELECT COUNT(n) FROM Notification n " +
            "WHERE (n.canal LIKE 'AGENT%' OR n.canal IS NULL) AND n.lu = false")
    long countAgentNonLues();

    /** 20 dernières notifications d'un canal donné (ex. "COMMISSAIRE:<email>"). */
    List<Notification> findTop20ByCanalOrderByDateEnvoiDesc(String canal);
}
