package univ.gov.campusfaso.accreditations_service.service.paiement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.accreditations_service.dao.entity.DemandeAccreditation;
import univ.gov.campusfaso.accreditations_service.dao.entity.FraisAnalyse;
import univ.gov.campusfaso.accreditations_service.dao.entity.HistoriquePaiement;
import univ.gov.campusfaso.accreditations_service.dao.entity.Notification;
import univ.gov.campusfaso.accreditations_service.dao.entity.Paiement;
import univ.gov.campusfaso.accreditations_service.dao.entity.Promoteur;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeNotification;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EModePaiement;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutPaiement;
import univ.gov.campusfaso.accreditations_service.dao.repository.FraisAnalyseRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.HistoriquePaiementRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.NotificationRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.PaiementRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeNotificationRepository;
import univ.gov.campusfaso.accreditations_service.service.AuditService;
import univ.gov.campusfaso.accreditations_service.service.EmailService;
import univ.gov.campusfaso.accreditations_service.service.NotificationSseService;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Orchestre le paiement des frais d'analyse d'une demande :
 *
 *   1. Trouve le tarif en vigueur (FraisAnalyse).
 *   2. Initie le paiement chez Faso Arzéka.
 *   3. Crée l'entité Paiement (EN_ATTENTE).
 *   4. À la réception du callback (ou via consulterStatut), met à jour à VALIDE
 *      et envoie un email de confirmation au promoteur.
 *
 * Idempotence : si un paiement existe déjà pour la demande, on retourne
 * l'existant au lieu d'en créer un second. Cela protège des doubles clics.
 */
@Service
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final FraisAnalyseRepository fraisAnalyseRepository;
    private final FasoArzekaClient fasoArzekaClient;
    private final AuditService auditService;
    private final EmailService emailService;
    private final NotificationRepository notificationRepository;
    private final TypeNotificationRepository typeNotificationRepository;
    private final NotificationSseService notificationSseService;
    private final HistoriquePaiementRepository historiquePaiementRepository;

    @Autowired
    public PaiementService(PaiementRepository paiementRepository,
                           FraisAnalyseRepository fraisAnalyseRepository,
                           FasoArzekaClient fasoArzekaClient,
                           AuditService auditService,
                           EmailService emailService,
                           NotificationRepository notificationRepository,
                           TypeNotificationRepository typeNotificationRepository,
                           NotificationSseService notificationSseService,
                           HistoriquePaiementRepository historiquePaiementRepository) {
        this.paiementRepository = paiementRepository;
        this.fraisAnalyseRepository = fraisAnalyseRepository;
        this.fasoArzekaClient = fasoArzekaClient;
        this.auditService = auditService;
        this.emailService = emailService;
        this.notificationRepository = notificationRepository;
        this.typeNotificationRepository = typeNotificationRepository;
        this.notificationSseService = notificationSseService;
        this.historiquePaiementRepository = historiquePaiementRepository;
    }

    /**
     * Démarre un paiement pour une demande, ou retourne le paiement existant.
     */
    @Transactional
    public Paiement initierPaiement(DemandeAccreditation demande, EModePaiement mode) {
        return paiementRepository
                .findByDemandeAccreditationIdDemandeAccreditation(demande.getIdDemandeAccreditation())
                .orElseGet(() -> creerNouveauPaiement(demande, mode));
    }

    private Paiement creerNouveauPaiement(DemandeAccreditation demande, EModePaiement mode) {
        FraisAnalyse frais = fraisAnalyseRepository
                .findTopByTypeDemandeIdTypeDemandeAndDateEntreeVigueurLessThanEqualOrderByDateEntreeVigueurDesc(
                        demande.getTypeDemande().getIdTypeDemande(), LocalDate.now())
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun tarif configure pour le type de demande "
                                + demande.getTypeDemande().getIdTypeDemande()));

        FasoArzekaClient.ReponseInitiation reponse = fasoArzekaClient.initierPaiement(
                frais.getMontant(), mode,
                "DEMANDE-" + demande.getIdDemandeAccreditation(),
                demande.getPromoteur().getEmail());

        Paiement paiement = new Paiement();
        paiement.setMontant(frais.getMontant());
        paiement.setModePaiement(mode);
        paiement.setStatutPaiement(EStatutPaiement.EN_ATTENTE);
        paiement.setReferenceExterne(reponse.referenceExterne);
        paiement.setDemandeAccreditation(demande);

        Paiement enregistre = paiementRepository.save(paiement);
        enregistre.setUrlRedirection(reponse.urlRedirection);
        auditService.tracer("PAIEMENT_INITIE", "Paiement", enregistre.getIdPaiement(),
                "ref=" + reponse.referenceExterne);
        enregistrerHistorique(enregistre, null, EStatutPaiement.EN_ATTENTE, "Paiement initié");
        return enregistre;
    }

    /** Trace un changement de statut de paiement dans l'historique dédié. */
    private void enregistrerHistorique(Paiement paiement, EStatutPaiement ancien,
                                        EStatutPaiement nouveau, String commentaire) {
        HistoriquePaiement historique = new HistoriquePaiement();
        historique.setPaiement(paiement);
        historique.setAncienStatut(ancien);
        historique.setNouveauStatut(nouveau);
        historique.setDateChangement(Instant.now());
        historique.setCommentaire(commentaire);
        historiquePaiementRepository.save(historique);
    }

    /** Historique des changements de statut du paiement d'une demande, du plus récent au plus ancien. */
    @Transactional(readOnly = true)
    public List<HistoriquePaiement> obtenirHistorique(Long idDemande) {
        return historiquePaiementRepository
                .findByPaiementDemandeAccreditationIdDemandeAccreditationOrderByDateChangementDesc(idDemande);
    }

    /** Statut courant du paiement d'une demande (EN_ATTENTE si aucun paiement). */
    @Transactional(readOnly = true)
    public EStatutPaiement statutPourDemande(Long idDemande) {
        return paiementRepository
                .findByDemandeAccreditationIdDemandeAccreditation(idDemande)
                .map(Paiement::getStatutPaiement)
                .orElse(EStatutPaiement.EN_ATTENTE);
    }

    /**
     * Force la validation d'un paiement (mode simulation).
     * Envoie également un email de confirmation au promoteur.
     */
    @Transactional
    public Paiement simulerValidation(Long idDemande, EModePaiement mode) {
        return paiementRepository
                .findByDemandeAccreditationIdDemandeAccreditation(idDemande)
                .map(p -> {
                    EStatutPaiement ancien = p.getStatutPaiement();
                    p.setStatutPaiement(EStatutPaiement.VALIDE);
                    p.setDatePaiement(Instant.now());
                    auditService.tracer("PAIEMENT_SIMULE_VALIDE", "Paiement", p.getIdPaiement(), null);
                    enregistrerHistorique(p, ancien, EStatutPaiement.VALIDE, "Validation simulée");
                    envoyerEmailConfirmation(p);
                    return p;
                })
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun paiement initié pour la demande " + idDemande));
    }

    /**
     * Appelée à la réception du callback Faso Arzéka.
     * Met à jour le statut et envoie un email de confirmation si VALIDE.
     */
    @Transactional
    public Paiement confirmerPaiement(String referenceExterne) {
        Paiement paiement = paiementRepository.findByReferenceExterne(referenceExterne)
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun paiement avec la reference " + referenceExterne));

        FasoArzekaClient.StatutPaiementExterne statut = fasoArzekaClient.consulterStatut(referenceExterne);
        EStatutPaiement ancien = paiement.getStatutPaiement();
        if (statut == FasoArzekaClient.StatutPaiementExterne.VALIDE) {
            paiement.setStatutPaiement(EStatutPaiement.VALIDE);
            paiement.setDatePaiement(Instant.now());
            auditService.tracer("PAIEMENT_VALIDE", "Paiement", paiement.getIdPaiement(), null);
            enregistrerHistorique(paiement, ancien, EStatutPaiement.VALIDE, "Confirmé par callback Faso Arzéka");
            envoyerEmailConfirmation(paiement);
        } else if (statut == FasoArzekaClient.StatutPaiementExterne.ECHOUE) {
            paiement.setStatutPaiement(EStatutPaiement.ECHOUE);
            auditService.tracer("PAIEMENT_ECHOUE", "Paiement", paiement.getIdPaiement(), null);
            enregistrerHistorique(paiement, ancien, EStatutPaiement.ECHOUE, "Échec confirmé par callback Faso Arzéka");
        }
        return paiement;
    }

    /**
     * Envoie l'email de confirmation ET crée une notification dashboard pour le promoteur.
     * Best-effort : un échec n'interrompt jamais la transaction de paiement.
     */
    private void envoyerEmailConfirmation(Paiement paiement) {
        DemandeAccreditation demande = paiement.getDemandeAccreditation();
        Promoteur promoteur = demande.getPromoteur();
        Long idDemande = demande.getIdDemandeAccreditation();
        String prenom = promoteur.getPrenomPromoteur();
        String montantFormate = paiement.getMontant().toPlainString() + " FCFA";

        String sujet = "Confirmation de paiement — Dossier #" + idDemande + " (MESRI/DGRI)";
        String corps = String.join("\n",
                "Bonjour " + prenom + ",",
                "",
                "Nous confirmons la bonne réception de votre paiement de frais d'analyse.",
                "",
                "  • Dossier n°     : " + idDemande,
                "  • Montant réglé  : " + montantFormate,
                "  • Référence      : " + paiement.getReferenceExterne(),
                "",
                "Votre dossier peut désormais être pris en instruction par les agents de la DGRI.",
                "Vous serez notifié(e) à chaque étape de son traitement.",
                "",
                "Cordialement,",
                "La Direction Générale de la Recherche et de l'Innovation — MESRI / Burkina Faso"
        );

        // Email (best-effort).
        if (promoteur.getEmail() != null) {
            emailService.envoyer(promoteur.getEmail(), sujet, corps);
        }

        // Notification dashboard + push SSE (best-effort).
        try {
            TypeNotification type = typeNotificationRepository
                    .findByLibelleTypeNotification("Information")
                    .orElseGet(() -> typeNotificationRepository.findAll().stream().findFirst().orElse(null));
            String canal = promoteur.getEmail() != null
                    ? NotificationSseService.canalPromoteur(promoteur.getEmail()) : null;

            Notification notification = new Notification();
            notification.setMessage(sujet);
            notification.setDateEnvoi(Instant.now());
            notification.setTypeNotification(type);
            notification.setDemandeAccreditation(demande);
            notification.setCanal(canal);
            Notification sauvee = notificationRepository.save(notification);

            if (canal != null) {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("id", sauvee.getIdNotification());
                payload.put("message", sujet);
                payload.put("idDemande", idDemande);
                payload.put("lu", false);
                payload.put("typeLibelle", "Information");
                notificationSseService.pousser(canal, payload);
            }
        } catch (Exception e) {
            // On n'interrompt jamais le paiement pour un échec de notification.
        }
    }
}
