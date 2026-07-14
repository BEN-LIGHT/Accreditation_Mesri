package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.NotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.EmailService;
import univ.gov.campusfaso.dgri_accreditation.service.NotificationService;
import univ.gov.campusfaso.dgri_accreditation.service.NotificationSseService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Notification", description = "Endpoints Notification")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.NOTIFICATION)
@Slf4j
public class NotificationController {

    private static final String CLE_MESSAGE = "message";
    private static final String CLE_DATE_ENVOI = "dateEnvoi";
    private static final String CLE_ID_DEMANDE = "idDemande";
    private static final String CLE_TYPE_LIBELLE = "typeLibelle";

    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final NotificationSseService sseService;
    private final EmailService emailService;

    // ── Endpoints historiques ──────────────────────────────────────────────

    @GetMapping()
    public ResponseEntity<List<NotificationDTO>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> getNotificationById(@PathVariable Long id)
            throws ResourceNotFoundException, DtoNullException {
        return ResponseEntity.ok(notificationService.findById(id));
    }

    @PostMapping()
    public ResponseEntity<NotificationDTO> createNotification(@RequestBody NotificationDTO dto)
            throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
        return new ResponseEntity<>(notificationService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationDTO> updateNotification(@PathVariable Long id,
                                                              @RequestBody NotificationDTO dto)
            throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
        return ResponseEntity.ok(notificationService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id)
            throws ResourceNotFoundException {
        notificationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ── Nouveaux endpoints ─────────────────────────────────────────────────

    /**
     * Flux SSE : le client s'abonne ici pour recevoir les notifications
     * en temps réel sans polling.
     *
     * Paramètre canal :
     *   - "PROMOTEUR:<email>"  pour un promoteur
     *   - "AGENT:<username>"   pour un agent
     *
     * Produces: text/event-stream (les EventSource ferment et rouvrent
     * automatiquement la connexion en cas d'erreur réseau).
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String canal) {
        return sseService.abonner(canal);
    }

    /**
     * Notifications récentes d'un promoteur (20 max), triées par date.
     * Retourne des objets minimalistes adaptés à l'affichage cloche.
     */
    @GetMapping("/mes-notifications")
    public ResponseEntity<List<Map<String, Object>>> mesNotifications(@RequestParam String email) {
        List<Notification> liste = notificationRepository
                .findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc(email);
        List<Map<String, Object>> reponse = liste.stream().map(n -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", n.getIdNotification());
            item.put(CLE_MESSAGE, n.getMessage());
            item.put("lu", n.isLu());
            item.put(CLE_DATE_ENVOI, n.getDateEnvoi());
            item.put(CLE_ID_DEMANDE,
                    n.getDemandeAccreditation() != null
                            ? n.getDemandeAccreditation().getIdDemandeAccreditation()
                            : null);
            item.put(CLE_TYPE_LIBELLE,
                    n.getTypeNotification() != null
                            ? n.getTypeNotification().getLibelleTypeNotification()
                            : null);
            return item;
        }).toList();
        return ResponseEntity.ok(reponse);
    }

    /**
     * Notifications récentes d'un commissaire expert (20 max), triées par date.
     * Contrairement au promoteur (filtré par email du promoteur du dossier),
     * un commissaire n'est jamais "le" promoteur d'une demande : on filtre
     * donc directement sur le canal SSE "COMMISSAIRE:<email>" dans lequel
     * ses notifications sont persistées (cf. DemandeWorkflowService.notifierCommissairesActifs).
     */
    @GetMapping("/mes-notifications-commissaire")
    public ResponseEntity<List<Map<String, Object>>> mesNotificationsCommissaire(@RequestParam String email) {
        List<Notification> liste = notificationRepository
                .findTop20ByCanalOrderByDateEnvoiDesc(NotificationSseService.canalCommissaire(email));
        List<Map<String, Object>> reponse = liste.stream().map(n -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", n.getIdNotification());
            item.put(CLE_MESSAGE, n.getMessage());
            item.put("lu", n.isLu());
            item.put(CLE_DATE_ENVOI, n.getDateEnvoi());
            item.put(CLE_ID_DEMANDE,
                    n.getDemandeAccreditation() != null
                            ? n.getDemandeAccreditation().getIdDemandeAccreditation()
                            : null);
            item.put(CLE_TYPE_LIBELLE,
                    n.getTypeNotification() != null
                            ? n.getTypeNotification().getLibelleTypeNotification()
                            : null);
            return item;
        }).toList();
        return ResponseEntity.ok(reponse);
    }

    /**
     * Notifications récentes pour les agents (toutes demandes, 20 max).
     * L'agent voit les soumissions et uploads qu'il n'a pas encore lus.
     */
    @GetMapping("/mes-notifications-agent")
    public ResponseEntity<List<Map<String, Object>>> mesNotificationsAgent() {
        List<Notification> liste = notificationRepository
                .findTop20AgentOrderByDateEnvoiDesc();
        List<Map<String, Object>> reponse = liste.stream().map(n -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", n.getIdNotification());
            item.put(CLE_MESSAGE, n.getMessage());
            item.put("lu", n.isLu());
            item.put(CLE_DATE_ENVOI, n.getDateEnvoi());
            item.put(CLE_ID_DEMANDE,
                    n.getDemandeAccreditation() != null
                            ? n.getDemandeAccreditation().getIdDemandeAccreditation()
                            : null);
            item.put(CLE_TYPE_LIBELLE,
                    n.getTypeNotification() != null
                            ? n.getTypeNotification().getLibelleTypeNotification()
                            : null);
            return item;
        }).toList();
        return ResponseEntity.ok(reponse);
    }

    /** Marque une notification comme lue. */
    @PutMapping("/{id}/lue")
    public ResponseEntity<Void> marquerLue(@PathVariable Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setLu(true);
            notificationRepository.save(n);
        });
        return ResponseEntity.noContent().build();
    }

    /** Marque TOUTES les notifications d'un promoteur comme lues. */
    @PutMapping("/tout-lire")
    public ResponseEntity<Void> toutMarquerLu(@RequestParam String email) {
        List<Notification> liste = notificationRepository
                .findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc(email);
        liste.forEach(n -> n.setLu(true));
        notificationRepository.saveAll(liste);
        return ResponseEntity.noContent().build();
    }

    /** Marque TOUTES les notifications d'un commissaire comme lues (miroir de /tout-lire). */
    @PutMapping("/tout-lire-commissaire")
    public ResponseEntity<Void> toutMarquerLuCommissaire(@RequestParam String email) {
        List<Notification> liste = notificationRepository
                .findTop20ByCanalOrderByDateEnvoiDesc(NotificationSseService.canalCommissaire(email));
        liste.forEach(n -> n.setLu(true));
        notificationRepository.saveAll(liste);
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint de DIAGNOSTIC SMTP : envoie un email de test et renvoie le
     * succès, ou l'erreur exacte en cas d'échec. Sert à valider la bascule
     * MailHog -> Gmail sans dérouler tout le workflow.
     */
    @PostMapping("/test-email")
    public ResponseEntity<Map<String, Object>> testEmail(@RequestParam String to) {
        Map<String, Object> reponse = new LinkedHashMap<>();
        try {
            emailService.sendEmail(to,
                    "Test de configuration SMTP — Plateforme DGRI",
                    """
                    Cet email confirme que l'envoi SMTP est correctement configuré.

                    Si vous le recevez, la messagerie de la plateforme est opérationnelle.

                    Plateforme d'accréditation DGRI.""");
            reponse.put("statut", "OK");
            reponse.put(CLE_MESSAGE, "Email envoyé à " + to);
            return ResponseEntity.ok(reponse);
        } catch (Exception e) {
            reponse.put("statut", "ECHEC");
            reponse.put("erreur", e.getClass().getSimpleName());
            reponse.put(CLE_MESSAGE, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(reponse);
        }
    }
}
