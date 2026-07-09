package univ.gov.campusfaso.accreditations_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import univ.gov.campusfaso.accreditations_service.dao.entity.JournalAudit;
import univ.gov.campusfaso.accreditations_service.dao.repository.JournalAuditRepository;

import java.time.Instant;

/**
 * Enregistre toutes les actions critiques du workflow dans le journal d'audit.
 * Le service est append-only : on n'expose pas de méthode de mise à jour
 * ou de suppression, pour préserver l'immuabilité de la trace.
 */
@Service
public class AuditService {

    private final JournalAuditRepository journalAuditRepository;

    @Autowired
    public AuditService(JournalAuditRepository journalAuditRepository) {
        this.journalAuditRepository = journalAuditRepository;
    }

    /**
     * Trace une action sur une entité métier.
     *
     * @param action  code court (ex : DEMANDE_SOUMISE, ARRETE_GENERE)
     * @param entite  nom logique de l'entité ciblée (ex : DemandeAccreditation)
     * @param entiteId identifiant technique
     * @param details texte libre ou JSON
     */
    public void tracer(String action, String entite, Long entiteId, String details) {
        tracer(action, entite, entiteId, details, null, null);
    }

    /**
     * Trace une action avec la valeur avant/après modification (pour les
     * actions de changement d'état paramétrable, ex : mise à jour d'un
     * critère d'éligibilité ou d'un tarif).
     *
     * @param oldValue valeur avant modification, ou null si non applicable
     * @param newValue valeur après modification, ou null si non applicable
     */
    public void tracer(String action, String entite, Long entiteId, String details,
                        String oldValue, String newValue) {
        JournalAudit log = new JournalAudit();
        log.setDateAction(Instant.now());
        log.setActeur(acteurCourant());
        log.setAction(action);
        log.setEntite(entite);
        log.setEntiteId(entiteId);
        log.setDetails(details);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setIpAddress(adresseIpCourante());
        journalAuditRepository.save(log);
    }

    /**
     * Adresse IP de la requête HTTP courante, au mieux-effort. Retourne null
     * hors contexte HTTP (tâche de fond, migration, test unitaire).
     */
    private String adresseIpCourante() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            return attrs.getRequest().getRemoteAddr();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Récupère le login de l'utilisateur courant depuis le contexte de
     * sécurité. Retourne "system" si aucune authentification (tâche de fond).
     */
    private String acteurCourant() {
        try {
            String name = SecurityContextHolder.getContext().getAuthentication().getName();
            return (name == null || name.isEmpty()) ? "system" : name;
        } catch (Exception e) {
            return "system";
        }
    }
}
