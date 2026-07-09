package univ.gov.campusfaso.accreditations_service.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.DemandeAccreditation;
import univ.gov.campusfaso.accreditations_service.dao.entity.Notification;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeNotification;
import univ.gov.campusfaso.accreditations_service.dao.repository.NotificationRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeNotificationRepository;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralise la notification d'un promoteur : email + persistance d'une
 * {@link Notification} (cloche du tableau de bord) + push temps-réel (SSE).
 *
 * Service extrait pour être RÉUTILISABLE par plusieurs déclencheurs
 * (transitions de workflow, renouvellement d'accréditation, ...) — principe
 * DRY (Don't Repeat Yourself).
 *
 * Tolérant aux pannes : un échec de notification ne doit JAMAIS interrompre
 * l'action métier qui l'a déclenchée.
 */
@Service
@RequiredArgsConstructor
public class NotificationPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);

    private final EmailService emailService;
    private final NotificationRepository notificationRepository;
    private final TypeNotificationRepository typeNotificationRepository;
    private final NotificationSseService notificationSseService;

    /**
     * Notifie le promoteur d'une demande : email + notification persistée +
     * push SSE si le promoteur est connecté.
     *
     * @param libelleType libellé du TypeNotification à rattacher
     *                    ("Information", "Action requise", "Décision finale").
     */
    public void notifierPromoteur(DemandeAccreditation demande, String sujet,
                                  String corps, String libelleType) {
        String emailPromoteur = demande.getPromoteur() != null
                ? demande.getPromoteur().getEmail() : null;

        // 1. Email (best-effort : EmailService avale déjà ses propres erreurs).
        if (emailPromoteur != null) {
            emailService.envoyer(emailPromoteur, sujet, corps);
        }

        // 2. Notification "cloche" + push SSE (best-effort).
        try {
            TypeNotification type = typeNotificationRepository
                    .findByLibelleTypeNotification(libelleType)
                    .orElseGet(() -> typeNotificationRepository.findAll().stream()
                            .findFirst().orElse(null));
            String canal = emailPromoteur != null
                    ? NotificationSseService.canalPromoteur(emailPromoteur) : null;

            Notification notification = new Notification();
            notification.setMessage(sujet);
            notification.setDateEnvoi(Instant.now());
            notification.setTypeNotification(type);
            notification.setDemandeAccreditation(demande);
            notification.setCanal(canal);
            Notification sauvee = notificationRepository.save(notification);

            // Push SSE immédiat si le promoteur est connecté.
            if (canal != null) {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("id", sauvee.getIdNotification());
                payload.put("message", sujet);
                payload.put("idDemande", demande.getIdDemandeAccreditation());
                payload.put("lu", false);
                payload.put("typeLibelle", libelleType);
                notificationSseService.pousser(canal, payload);
            }
        } catch (Exception e) {
            // On n'interrompt jamais l'action métier pour un échec de notification.
            log.warn("Echec de la notification promoteur (demande #{}) : {}",
                    demande.getIdDemandeAccreditation(), e.getMessage());
        }
    }
}
