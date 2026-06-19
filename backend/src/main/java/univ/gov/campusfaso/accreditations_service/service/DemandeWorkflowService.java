package univ.gov.campusfaso.accreditations_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.accreditations_service.dao.entity.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.*;
import univ.gov.campusfaso.accreditations_service.dao.repository.*;
import univ.gov.campusfaso.accreditations_service.exception.CritereNonSatisfaitException;
import univ.gov.campusfaso.accreditations_service.exception.PaiementRequisException;
import univ.gov.campusfaso.accreditations_service.exception.PvRequisException;
import univ.gov.campusfaso.accreditations_service.service.workflow.DemandeWorkflow;

import univ.gov.campusfaso.accreditations_service.dto.MiseAJourBrouillonRequest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Orchestre les transitions de statut d'une demande d'accréditation
 * (cahier §5.2). Chaque méthode publique correspond à une action métier
 * (CU 02, 03, 04...).
 *
 * Toute transition passe par {@link DemandeWorkflow#assertTransitionAutorisee}
 * pour garantir le respect du cycle de vie.
 */
@Service
public class DemandeWorkflowService {

    private final DemandeAccreditationRepository demandeRepository;
    private final ArreteService arreteService;
    private final EmailService emailService;
    private final AuditService auditService;
    private final PaiementRepository paiementRepository;
    private final CritereEligibiliteRepository critereRepository;
    private final DocumentRepository documentRepository;

    /** Boîte des agents instructeurs DGRI (notifications internes). */
    @Value("${app.mail.dgri:agents-dgri@mesri.gov.bf}")
    private String emailDgri;

    /** Répertoire de stockage des pièces (PV de délibération inclus). */
    @Value("${file.upload.base-dir:accreditations/uploads}")
    private String uploadDir;

    // Persistance des notifications "dashboard" (en plus de l'email).
    private final NotificationRepository notificationRepository;
    private final TypeNotificationRepository typeNotificationRepository;
    private final NotificationSseService notificationSseService;

    // Repositories utilisés pour la création de brouillons "démo".
    private final PromoteurRepository promoteurRepository;
    private final EtablissementRepository etablissementRepository;
    private final SessionAccreditationRepository sessionRepository;
    private final TypeDemandeRepository typeDemandeRepository;
    private final TypeEtablissementRepository typeEtablissementRepository;
    private final TypeRechercheRepository typeRechercheRepository;
    private final AnneeRepository anneeRepository;

    @Autowired
    public DemandeWorkflowService(DemandeAccreditationRepository demandeRepository,
                                  ArreteService arreteService,
                                  EmailService emailService,
                                  AuditService auditService,
                                  PromoteurRepository promoteurRepository,
                                  EtablissementRepository etablissementRepository,
                                  SessionAccreditationRepository sessionRepository,
                                  TypeDemandeRepository typeDemandeRepository,
                                  TypeEtablissementRepository typeEtablissementRepository,
                                  TypeRechercheRepository typeRechercheRepository,
                                  AnneeRepository anneeRepository,
                                  NotificationRepository notificationRepository,
                                  TypeNotificationRepository typeNotificationRepository,
                                  NotificationSseService notificationSseService,
                                  PaiementRepository paiementRepository,
                                  CritereEligibiliteRepository critereRepository,
                                  DocumentRepository documentRepository) {
        this.demandeRepository = demandeRepository;
        this.arreteService = arreteService;
        this.emailService = emailService;
        this.auditService = auditService;
        this.paiementRepository = paiementRepository;
        this.critereRepository = critereRepository;
        this.documentRepository = documentRepository;
        this.notificationRepository = notificationRepository;
        this.typeNotificationRepository = typeNotificationRepository;
        this.notificationSseService = notificationSseService;
        this.promoteurRepository = promoteurRepository;
        this.etablissementRepository = etablissementRepository;
        this.sessionRepository = sessionRepository;
        this.typeDemandeRepository = typeDemandeRepository;
        this.typeEtablissementRepository = typeEtablissementRepository;
        this.typeRechercheRepository = typeRechercheRepository;
        this.anneeRepository = anneeRepository;
    }

    // -----------------------------------------------------------------
    // Création d'un brouillon "démo" : auto-instancie les entités liées
    // (Promoteur, Établissement, Session) si elles n'existent pas encore.
    // Sert à débloquer l'UI tant que les vrais formulaires (profil
    // promoteur, fiche établissement) ne sont pas branchés.
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation creerBrouillonDemo(String libelle, String emailJwt) {
        Promoteur promoteur = trouverOuCreerPromoteurDemo(emailJwt);
        Etablissement etablissement = trouverOuCreerEtablissementDemo(promoteur);
        SessionAccreditation session = trouverOuCreerSessionDemo();
        TypeDemande typeDemande = premierOuLeve(typeDemandeRepository.findAll(), "TypeDemande");

        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setLibelleDemande(libelle == null || libelle.isEmpty() ? "Nouveau dossier" : libelle);
        demande.setStatutDemande(EStatutDemande.BROUILLON);
        demande.setPromoteur(promoteur);
        demande.setEtablissement(etablissement);
        demande.setSessionAccreditation(session);
        demande.setTypeDemande(typeDemande);

        DemandeAccreditation enregistree = demandeRepository.save(demande);
        auditService.tracer("BROUILLON_CREE", "DemandeAccreditation",
                enregistree.getIdDemandeAccreditation(), libelle);
        return enregistree;
    }

    /**
     * Cherche d'abord le promoteur par son email Keycloak pour garantir que les
     * notifications s'affichent dans le bon tableau de bord. Si non trouvé, on
     * crée un promoteur avec cet email. Fallback sur le premier promoteur en base
     * si aucun email n'est fourni (mode dev sans Keycloak).
     */
    private Promoteur trouverOuCreerPromoteurDemo(String emailJwt) {
        if (emailJwt != null && !emailJwt.isEmpty()) {
            return promoteurRepository.findByEmail(emailJwt).orElseGet(() -> {
                Promoteur p = new Promoteur();
                p.setNomPromoteur("Promoteur");
                p.setPrenomPromoteur("(à renseigner)");
                p.setEmail(emailJwt);
                p.setTelephone("+22600000000");
                p.setAdresse("Ouagadougou");
                p.setGradePromoteur("M.");
                p.setNational(true);
                p.setTypePromoteur(ETypePromoteur.PHYSIQUE);
                return promoteurRepository.save(p);
            });
        }
        return promoteurRepository.findAll().stream().findFirst().orElseGet(() -> {
            Promoteur p = new Promoteur();
            p.setNomPromoteur("Promoteur");
            p.setPrenomPromoteur("Démo");
            p.setEmail("promoteur.demo@mesri.gov.bf");
            p.setTelephone("+22600000000");
            p.setAdresse("Ouagadougou");
            p.setGradePromoteur("Pr");
            p.setNational(true);
            p.setTypePromoteur(ETypePromoteur.PHYSIQUE);
            return promoteurRepository.save(p);
        });
    }

    private Etablissement trouverOuCreerEtablissementDemo(Promoteur promoteur) {
        return etablissementRepository.findAll().stream().findFirst().orElseGet(() -> {
            Etablissement e = new Etablissement();
            e.setNomEtablissement("Établissement démo");
            e.setSigle("DEMO");
            e.setStatutJuridique(EStatutJuridique.SARL);
            e.setRegion("Centre");
            e.setProvince("Kadiogo");
            e.setCommune("Ouagadougou");
            e.setAdresseEtablissement("Avenue Kwame N'Krumah");
            e.setTelephoneEtablissement("+22625000000");
            e.setEmailEtablissement("contact@demo.bf");
            e.setDateCreation(LocalDate.now());
            e.setStatutEtablissement(EStatutEtablissement.EN_CREATION);
            e.setPromoteur(promoteur);
            e.setTypeEtablissement(premierOuLeve(typeEtablissementRepository.findAll(), "TypeEtablissement"));
            e.setTypeRecherche(premierOuLeve(typeRechercheRepository.findAll(), "TypeRecherche"));
            return etablissementRepository.save(e);
        });
    }

    private SessionAccreditation trouverOuCreerSessionDemo() {
        return sessionRepository.findAll().stream().findFirst().orElseGet(() -> {
            Annee annee = premierOuLeve(anneeRepository.findAll(), "Annee");
            SessionAccreditation s = new SessionAccreditation();
            s.setLibelleSession("Session " + annee.getLibelleAnnee());
            s.setDescriptionSession("Session par défaut");
            s.setDateOuverture(LocalDate.now());
            s.setDateFermeture(LocalDate.now().plusMonths(6));
            s.setAnnee(annee);
            s.setEtatSession(EEtatSession.OUVERT);
            return sessionRepository.save(s);
        });
    }

    private <T> T premierOuLeve(List<T> liste, String nomEntite) {
        if (liste.isEmpty()) {
            throw new IllegalStateException(
                    "Aucun " + nomEntite + " seedé. Vérifier la migration V3__seed_donnees_initiales.sql.");
        }
        return liste.get(0);
    }

    // -----------------------------------------------------------------
    // Suppression définitive d'un brouillon par le promoteur.
    // Refusée si le dossier a déjà été soumis (traçabilité audit DGRI).
    // -----------------------------------------------------------------
    @Transactional
    public void supprimerBrouillon(Long idDemande) {
        DemandeAccreditation demande = chargerOuLever(idDemande);
        if (demande.getStatutDemande() != EStatutDemande.BROUILLON) {
            throw new IllegalStateException(
                    "Seul un dossier au statut BROUILLON peut être supprimé. "
                            + "Statut actuel : " + demande.getStatutDemande());
        }
        demandeRepository.delete(demande);
        auditService.tracer("BROUILLON_SUPPRIME", "DemandeAccreditation", idDemande, null);
    }

    // -----------------------------------------------------------------
    // Mise à jour fine d'un brouillon : persiste les champs des étapes
    // 1 (Promoteur), 2 (Demande) et 3 (Établissement) en base.
    // Seuls les champs non-null de la requête sont appliqués.
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation mettreAJourBrouillon(Long id, MiseAJourBrouillonRequest req) {
        DemandeAccreditation demande = chargerOuLever(id);
        if (demande.getStatutDemande() != EStatutDemande.BROUILLON) {
            throw new IllegalStateException(
                    "Seul un brouillon peut être mis à jour via cette opération. "
                            + "Statut actuel : " + demande.getStatutDemande());
        }

        // Étape 2 : champs de la demande elle-même
        if (req.getIntituleProjet() != null) {
            demande.setLibelleDemande(req.getIntituleProjet());
        }
        if (req.getIdTypeDemande() != null) {
            TypeDemande typeDemande = typeDemandeRepository.findById(req.getIdTypeDemande())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "TypeDemande introuvable : " + req.getIdTypeDemande()));
            demande.setTypeDemande(typeDemande);
        }

        // Étape 1 : mise à jour du Promoteur lié
        Promoteur promoteur = demande.getPromoteur();
        if (req.getNomPromoteur() != null)       promoteur.setNomPromoteur(req.getNomPromoteur());
        if (req.getPrenomPromoteur() != null)    promoteur.setPrenomPromoteur(req.getPrenomPromoteur());
        if (req.getEmailPromoteur() != null)     promoteur.setEmail(req.getEmailPromoteur());
        if (req.getTelephonePromoteur() != null) promoteur.setTelephone(req.getTelephonePromoteur());
        if (req.getGradePromoteur() != null)     promoteur.setGradePromoteur(req.getGradePromoteur());
        if (req.getNational() != null)           promoteur.setNational(req.getNational());
        if (req.getTypePromoteur() != null && !req.getTypePromoteur().isEmpty()) {
            promoteur.setTypePromoteur(ETypePromoteur.valueOf(req.getTypePromoteur()));
        }
        promoteurRepository.save(promoteur);

        // Étape 3 : mise à jour de l'Établissement lié
        Etablissement etab = demande.getEtablissement();
        if (req.getNomEtablissement() != null)        etab.setNomEtablissement(req.getNomEtablissement());
        if (req.getSigle() != null)                   etab.setSigle(req.getSigle());
        if (req.getStatutJuridique() != null && !req.getStatutJuridique().isEmpty()) {
            etab.setStatutJuridique(EStatutJuridique.valueOf(req.getStatutJuridique()));
        }
        if (req.getRegion() != null)                  etab.setRegion(req.getRegion());
        if (req.getProvince() != null)                etab.setProvince(req.getProvince());
        if (req.getCommune() != null)                 etab.setCommune(req.getCommune());
        if (req.getAdresseEtablissement() != null)    etab.setAdresseEtablissement(req.getAdresseEtablissement());
        if (req.getTelephoneEtablissement() != null)  etab.setTelephoneEtablissement(req.getTelephoneEtablissement());
        if (req.getEmailEtablissement() != null)      etab.setEmailEtablissement(req.getEmailEtablissement());
        if (req.getSiteWeb() != null)                 etab.setSiteWeb(req.getSiteWeb());
        if (req.getDateCreation() != null)            etab.setDateCreation(req.getDateCreation());
        if (req.getIdTypeEtablissement() != null) {
            etab.setTypeEtablissement(typeEtablissementRepository.findById(req.getIdTypeEtablissement())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "TypeEtablissement introuvable : " + req.getIdTypeEtablissement())));
        }
        if (req.getIdTypeRecherche() != null) {
            etab.setTypeRecherche(typeRechercheRepository.findById(req.getIdTypeRecherche())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "TypeRecherche introuvable : " + req.getIdTypeRecherche())));
        }
        etablissementRepository.save(etab);

        auditService.tracer("BROUILLON_MIS_A_JOUR", "DemandeAccreditation", id, req.getIntituleProjet());
        return demande;
    }

    // -----------------------------------------------------------------
    // CU 02 — Soumission par le promoteur (BROUILLON -> SOUMISE)
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation soumettre(Long idDemande) {
        DemandeAccreditation demande = chargerOuLever(idDemande);
        DemandeWorkflow.assertTransitionAutorisee(demande.getStatutDemande(), EStatutDemande.SOUMISE);

        // RG-03 : vérifier les critères d'éligibilité OBLIGATOIRES.
        verifierEligibilite(demande);

        demande.setStatutDemande(EStatutDemande.SOUMISE);
        demande.setDateSoumission(Instant.now());
        auditService.tracer("DEMANDE_SOUMISE", "DemandeAccreditation", idDemande, null);

        // P2 : prévenir les agents DGRI qu'un nouveau dossier est arrivé (email + SSE).
        notifierAgents(demande,
                "Nouveau dossier soumis (#" + idDemande + ")",
                "Bonjour,\n\nUn nouveau dossier d'accreditation (#" + idDemande + " - "
                        + libelleLisible(demande) + ") vient d'etre soumis.\n"
                        + "Il sera instruisible des que les frais d'analyse auront ete regles.\n\n"
                        + "Plateforme DGRI.");
        return demande;
    }

    /**
     * RG-03 — Contrôle d'éligibilité à la soumission.
     *
     * Charge les critères ACTIFS, de niveau OBLIGATOIRE et en vigueur pour le
     * type de la demande. S'il en existe, le dossier doit au minimum contenir
     * des pièces justificatives : un dossier vide ne peut prétendre satisfaire
     * des critères obligatoires.
     *
     * Limite assumée : les critères étant des libellés libres (pas de lien
     * structuré vers une pièce précise), la vérification fine de chaque critère
     * reste à la charge de l'agent lors de l'instruction. La plateforme garantit
     * ici l'invariant automatisable (dossier non vide) et expose au promoteur la
     * liste des critères obligatoires à respecter.
     */
    private void verifierEligibilite(DemandeAccreditation demande) {
        List<CritereEligibilite> criteresObligatoires = critereRepository
                .findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                        demande.getTypeDemande().getIdTypeDemande(), LocalDate.now())
                .stream()
                .filter(c -> c.getNiveau() == ENiveauCritere.OBLIGATOIRE)
                .collect(Collectors.toList());

        if (criteresObligatoires.isEmpty()) {
            return; // Aucun critère obligatoire défini : rien à bloquer.
        }

        long nbDocuments = documentRepository
                .countByDemandeAccreditationIdDemandeAccreditation(demande.getIdDemandeAccreditation());
        if (nbDocuments == 0) {
            List<String> libelles = criteresObligatoires.stream()
                    .map(CritereEligibilite::getLibelle)
                    .collect(Collectors.toList());
            throw new CritereNonSatisfaitException(
                    "Votre dossier ne contient aucune pièce justificative alors que des critères "
                            + "obligatoires doivent être satisfaits. Merci de joindre les pièces requises "
                            + "avant de soumettre.",
                    libelles);
        }
    }

    // -----------------------------------------------------------------
    // CU 03 — Prise en charge par l'agent (SOUMISE -> EN_INSTRUCTION)
    //
    // RG-04 : l'instruction ne peut démarrer que si les frais d'analyse ont
    // été réglés. La soumission et le paiement sont deux actes distincts
    // (cf. PaiementController#simuler) : on bloque donc ici, à l'entrée en
    // instruction, et non à la soumission.
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation prendreEnInstruction(Long idDemande) {
        DemandeAccreditation demande = chargerOuLever(idDemande);
        DemandeWorkflow.assertTransitionAutorisee(demande.getStatutDemande(), EStatutDemande.EN_INSTRUCTION);

        // RG-04 : exiger un paiement VALIDE avant toute instruction.
        boolean fraisRegles = paiementRepository
                .existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(
                        idDemande, EStatutPaiement.VALIDE);
        if (!fraisRegles) {
            throw new PaiementRequisException(
                    "Les frais d'analyse de ce dossier doivent être réglés avant le début de l'instruction.");
        }

        demande.setStatutDemande(EStatutDemande.EN_INSTRUCTION);
        auditService.tracer("DEMANDE_EN_INSTRUCTION", "DemandeAccreditation", idDemande, null);

        // Notifier le promoteur que son dossier est pris en charge.
        String nomEtab = demande.getEtablissement() != null
                ? demande.getEtablissement().getNomEtablissement() : libelleLisible(demande);
        notifierPromoteur(demande,
                "Votre dossier est en cours d'instruction",
                "Madame, Monsieur,\n\n"
                        + "Nous avons le plaisir de vous informer que votre dossier de demande d'accréditation "
                        + "n°" + idDemande + " relatif à l'établissement « " + nomEtab + " » "
                        + "a été pris en charge et est désormais en cours d'instruction par les services "
                        + "compétents de la Direction Générale de la Recherche et de l'Innovation (DGRI).\n\n"
                        + "Nous vous tiendrons informé(e) de l'évolution de votre dossier.\n\n"
                        + "Veuillez agréer, Madame, Monsieur, l'expression de nos salutations distinguées.\n\n"
                        + "Direction Générale de la Recherche et de l'Innovation\n"
                        + "Ministère de l'Enseignement Supérieur, de la Recherche et de l'Innovation\n"
                        + "Burkina Faso",
                "En instruction");
        return demande;
    }

    // -----------------------------------------------------------------
    // CU 03 (alt) — Demande de compléments avec motif obligatoire.
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation demanderComplements(Long idDemande, String motif) {
        Objects.requireNonNull(motif, "Le motif est obligatoire");
        DemandeAccreditation demande = chargerOuLever(idDemande);
        DemandeWorkflow.assertTransitionAutorisee(demande.getStatutDemande(), EStatutDemande.COMPLEMENTS_REQUIS);
        demande.setStatutDemande(EStatutDemande.COMPLEMENTS_REQUIS);
        demande.setMotifComplements(motif);
        auditService.tracer("DEMANDE_COMPLEMENTS_REQUIS", "DemandeAccreditation", idDemande, motif);
        String nomEtabC = demande.getEtablissement() != null
                ? demande.getEtablissement().getNomEtablissement() : libelleLisible(demande);
        notifierPromoteur(demande,
                "Compléments requis — Dossier n°" + demande.getIdDemandeAccreditation(),
                "Madame, Monsieur,\n\n"
                        + "Après examen préliminaire de votre dossier de demande d'accréditation "
                        + "n°" + demande.getIdDemandeAccreditation()
                        + " relatif à l'établissement « " + nomEtabC + " », "
                        + "les services de la DGRI ont identifié des informations manquantes ou incomplètes "
                        + "nécessitant votre intervention.\n\n"
                        + "Motif détaillé :\n" + motif + "\n\n"
                        + "Nous vous invitons à vous connecter sur la plateforme et à compléter votre "
                        + "dossier dans les meilleurs délais.\n\n"
                        + "Veuillez agréer, Madame, Monsieur, l'expression de nos salutations distinguées.\n\n"
                        + "Direction Générale de la Recherche et de l'Innovation — DGRI\n"
                        + "Ministère de l'Enseignement Supérieur, de la Recherche et de l'Innovation\n"
                        + "Burkina Faso",
                "Action requise");
        return demande;
    }

    // -----------------------------------------------------------------
    // CU 03 (resume) — Le promoteur a renvoyé ses compléments.
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation soumettreComplements(Long idDemande) {
        DemandeAccreditation demande = chargerOuLever(idDemande);
        DemandeWorkflow.assertTransitionAutorisee(demande.getStatutDemande(), EStatutDemande.EN_INSTRUCTION);
        demande.setStatutDemande(EStatutDemande.EN_INSTRUCTION);
        demande.setMotifComplements(null);
        auditService.tracer("COMPLEMENTS_SOUMIS", "DemandeAccreditation", idDemande, null);

        // P2 : prévenir les agents DGRI que les compléments sont disponibles (email + SSE).
        notifierAgents(demande,
                "Compléments renvoyés (dossier #" + idDemande + ")",
                "Bonjour,\n\nLe promoteur a renvoye les complements demandes pour le dossier #"
                        + idDemande + " (" + libelleLisible(demande) + ").\n"
                        + "Le dossier est de nouveau en instruction.\n\nPlateforme DGRI.");
        return demande;
    }

    // -----------------------------------------------------------------
    // CU 03 (fin) — Transmission à la commission (hors plateforme).
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation transmettreCommission(Long idDemande) {
        DemandeAccreditation demande = chargerOuLever(idDemande);
        DemandeWorkflow.assertTransitionAutorisee(demande.getStatutDemande(), EStatutDemande.EN_EVALUATION);
        demande.setStatutDemande(EStatutDemande.EN_EVALUATION);
        auditService.tracer("DEMANDE_TRANSMISE_COMMISSION", "DemandeAccreditation", idDemande, null);
        String nomEtabT = demande.getEtablissement() != null
                ? demande.getEtablissement().getNomEtablissement() : libelleLisible(demande);
        notifierPromoteur(demande,
                "Votre dossier est soumis à la commission d'experts",
                "Madame, Monsieur,\n\n"
                        + "Nous avons l'honneur de vous informer que votre dossier de demande "
                        + "d'accréditation n°" + demande.getIdDemandeAccreditation()
                        + " relatif à l'établissement « " + nomEtabT + " » "
                        + "a été examiné par nos services et transmis à la commission nationale "
                        + "d'évaluation des établissements privés de recherche.\n\n"
                        + "La commission procédera à une analyse approfondie de votre dossier. "
                        + "Vous serez informé(e) dans les meilleurs délais de la décision rendue.\n\n"
                        + "Veuillez agréer, Madame, Monsieur, l'expression de nos salutations distinguées.\n\n"
                        + "Direction Générale de la Recherche et de l'Innovation — DGRI\n"
                        + "Ministère de l'Enseignement Supérieur, de la Recherche et de l'Innovation\n"
                        + "Burkina Faso",
                "Information");
        return demande;
    }

    // -----------------------------------------------------------------
    // CU 04 — Upload résultats de la commission (EN_EVALUATION -> RESULTATS_UPLOADES)
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation uploaderResultats(Long idDemande, EAvis avis) {
        Objects.requireNonNull(avis, "L'avis est obligatoire");
        DemandeAccreditation demande = chargerOuLever(idDemande);
        DemandeWorkflow.assertTransitionAutorisee(demande.getStatutDemande(), EStatutDemande.RESULTATS_UPLOADES);
        demande.setStatutDemande(EStatutDemande.RESULTATS_UPLOADES);
        demande.setAvis(avis);
        auditService.tracer("RESULTATS_UPLOADES", "DemandeAccreditation", idDemande, "avis=" + avis);
        return demande;
    }

    // -----------------------------------------------------------------
    // CU 04 (fin) — Validation finale.
    // Génère l'arrêté si décision favorable, notifie dans tous les cas.
    // -----------------------------------------------------------------
    @Transactional
    public DemandeAccreditation finaliserDecision(Long idDemande, boolean favorable, String motifSiRejet) {
        DemandeAccreditation demande = chargerOuLever(idDemande);
        EStatutDemande cible = favorable ? EStatutDemande.ACCREDITEE : EStatutDemande.REJETEE;
        DemandeWorkflow.assertTransitionAutorisee(demande.getStatutDemande(), cible);

        // RG-07 : une accréditation doit s'appuyer sur le PV de délibération.
        // On l'exige donc pour une décision favorable (le rejet est justifié
        // par le motif obligatoire, traité plus bas).
        if (favorable && !pvResultatsExiste(idDemande)) {
            throw new PvRequisException(
                    "Le procès-verbal de délibération de la commission doit être déposé "
                            + "avant d'accréditer ce dossier.");
        }

        demande.setStatutDemande(cible);
        demande.setDateDecision(LocalDate.now());

        if (favorable) {
            Arrete arrete = arreteService.genererPourDemande(demande);
            demande.setNumeroAccreditation(arrete.getNumeroArrete());
            demande.setDateValidite(arrete.getDateSignature());
            demande.setDateExpiration(arrete.getDateExpiration());
            demande.getEtablissement().setStatutEtablissement(EStatutEtablissement.OUVERT);
            // La notification au promoteur est VOLONTAIREMENT absente ici :
            // l'agent décide explicitement du moment de la notifier via
            // notifierDecisionAccreditation() (endpoint /notifier-promoteur).
            auditService.tracer("DEMANDE_ACCREDITEE", "DemandeAccreditation", idDemande,
                    "numero=" + arrete.getNumeroArrete());
        } else {
            Objects.requireNonNull(motifSiRejet, "Le motif de rejet est obligatoire");
            demande.setMotifRejet(motifSiRejet);
            String nomEtabR = demande.getEtablissement() != null
                    ? demande.getEtablissement().getNomEtablissement() : libelleLisible(demande);
            notifierPromoteur(demande,
                    "Décision de rejet — Dossier n°" + idDemande,
                    "Madame, Monsieur,\n\n"
                            + "Après délibération de la commission nationale d'évaluation, nous vous "
                            + "informons que votre demande d'accréditation n°" + idDemande
                            + " relative à l'établissement « " + nomEtabR + " » "
                            + "n'a pas été retenue.\n\n"
                            + "Motif de la décision :\n" + motifSiRejet + "\n\n"
                            + "Vous avez la possibilité de déposer un nouveau dossier corrigé en tenant "
                            + "compte des observations formulées ci-dessus.\n\n"
                            + "Pour toute question, nous vous invitons à contacter nos services.\n\n"
                            + "Veuillez agréer, Madame, Monsieur, l'expression de nos salutations distinguées.\n\n"
                            + "Direction Générale de la Recherche et de l'Innovation — DGRI\n"
                            + "Ministère de l'Enseignement Supérieur, de la Recherche et de l'Innovation\n"
                            + "Burkina Faso",
                    "Décision finale");
            auditService.tracer("DEMANDE_REJETEE", "DemandeAccreditation", idDemande, motifSiRejet);
        }
        return demande;
    }

    /**
     * Notifie le promoteur de deux façons :
     *   1. par email (comme avant) ;
     *   2. en persistant une {@link Notification} affichée dans son tableau de bord.
     *
     * Tolérant aux pannes : un échec de notification ne doit jamais faire
     * échouer la transition de statut elle-même.
     *
     * @param libelleType libellé du TypeNotification à rattacher
     *                    ("Information", "Action requise", "Décision finale").
     */
    private void notifierPromoteur(DemandeAccreditation demande, String sujet,
                                   String corps, String libelleType) {
        String emailPromoteur = demande.getPromoteur() != null
                ? demande.getPromoteur().getEmail() : null;

        // 1. Email (best-effort).
        if (emailPromoteur != null) {
            emailService.envoyer(emailPromoteur, sujet, corps);
        }

        // 2. Notification dashboard + push SSE (best-effort).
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
                java.util.Map<String, Object> payload = new java.util.LinkedHashMap<>();
                payload.put("id", sauvee.getIdNotification());
                payload.put("message", sujet);
                payload.put("idDemande", demande.getIdDemandeAccreditation());
                payload.put("lu", false);
                payload.put("typeLibelle", libelleType);
                notificationSseService.pousser(canal, payload);
            }
        } catch (Exception e) {
            // On n'interrompt jamais le workflow pour un échec de notification.
        }
    }

    // -----------------------------------------------------------------
    // Notification explicite du promoteur après accréditation
    // (appelée par l'agent via le bouton « Notifier le promoteur »).
    // -----------------------------------------------------------------
    @Transactional
    public void notifierDecisionAccreditation(Long idDemande) {
        DemandeAccreditation demande = chargerOuLever(idDemande);
        if (demande.getStatutDemande() != EStatutDemande.ACCREDITEE) {
            throw new IllegalStateException(
                    "La notification n'est disponible que pour un dossier au statut ACCREDITEE. "
                            + "Statut actuel : " + demande.getStatutDemande());
        }
        String nomEtabA = demande.getEtablissement() != null
                ? demande.getEtablissement().getNomEtablissement() : libelleLisible(demande);
        notifierPromoteur(demande,
                "Félicitations — Accréditation accordée !",
                "Madame, Monsieur,\n\n"
                        + "Nous avons le très grand plaisir de vous informer que votre demande "
                        + "d'accréditation n°" + idDemande
                        + " relative à l'établissement « " + nomEtabA + " » "
                        + "a été approuvée par la commission nationale d'évaluation.\n\n"
                        + "Numéro d'arrêté : " + demande.getNumeroAccreditation() + "\n"
                        + "Validité : jusqu'au " + demande.getDateExpiration() + "\n\n"
                        + "Votre arrêté officiel est disponible au téléchargement sur la plateforme "
                        + "d'accréditation de la DGRI. Nous vous invitons à en prendre connaissance.\n\n"
                        + "Veuillez agréer, Madame, Monsieur, l'expression de nos sincères félicitations "
                        + "et de nos salutations distinguées.\n\n"
                        + "Direction Générale de la Recherche et de l'Innovation — DGRI\n"
                        + "Ministère de l'Enseignement Supérieur, de la Recherche et de l'Innovation\n"
                        + "Burkina Faso",
                "Décision finale");
        auditService.tracer("PROMOTEUR_NOTIFIE_ACCREDITATION", "DemandeAccreditation", idDemande,
                demande.getNumeroAccreditation());
    }

    /**
     * Notifie les agents DGRI par email ET via push SSE vers tous les agents connectés.
     */
    private void notifierAgents(String sujet, String corps) {
        if (emailDgri != null && !emailDgri.trim().isEmpty()) {
            emailService.envoyer(emailDgri, sujet, corps);
        }
        try {
            java.util.Map<String, Object> payload = new java.util.LinkedHashMap<>();
            payload.put("message", sujet);
            payload.put("lu", false);
            notificationSseService.diffuserAgents(payload);
        } catch (Exception e) {
            // best-effort
        }
    }

    /**
     * notifierAgents avec contexte de demande (ajoute idDemande au push SSE
     * et persiste la notification en base avec canal AGENT).
     */
    private void notifierAgents(DemandeAccreditation demande, String sujet, String corps) {
        notifierAgents(sujet, corps);
        try {
            // Type "Information" pour les alertes agent (nouveau dossier, compléments soumis).
            TypeNotification type = typeNotificationRepository
                    .findByLibelleTypeNotification("Information")
                    .orElseGet(() -> typeNotificationRepository.findAll().stream().findFirst().orElse(null));
            Notification notification = new Notification();
            notification.setMessage(sujet);
            notification.setDateEnvoi(Instant.now());
            notification.setTypeNotification(type);
            notification.setDemandeAccreditation(demande);
            notification.setCanal("AGENT");
            Notification sauvee = notificationRepository.save(notification);

            java.util.Map<String, Object> payload = new java.util.LinkedHashMap<>();
            payload.put("id", sauvee.getIdNotification());
            payload.put("message", sujet);
            payload.put("idDemande", demande.getIdDemandeAccreditation());
            payload.put("lu", false);
            payload.put("typeLibelle", type != null ? type.getLibelleTypeNotification() : "Information");
            notificationSseService.diffuserAgents(payload);
        } catch (Exception e) {
            // best-effort
        }
    }

    /** Libellé court d'une demande pour les messages (jamais null). */
    private String libelleLisible(DemandeAccreditation demande) {
        return demande.getLibelleDemande() != null ? demande.getLibelleDemande() : "sans libellé";
    }

    /**
     * RG-07 — Vrai si un fichier de PV/délibération a été déposé pour la demande.
     * Le fichier est stocké par DemandeWorkflowController#uploaderResultatsFichier
     * sous {uploadDir}/resultats/{id}.{extension}. On le retrouve par préfixe
     * "{id}" (avec ou sans extension), comme le fait l'endpoint de téléchargement.
     */
    private boolean pvResultatsExiste(Long idDemande) {
        Path dossierResultats = Paths.get(uploadDir, "resultats");
        if (!Files.exists(dossierResultats)) {
            return false;
        }
        try (Stream<Path> stream = Files.list(dossierResultats)) {
            return stream.anyMatch(p -> {
                String nom = p.getFileName().toString();
                return nom.equals(String.valueOf(idDemande)) || nom.startsWith(idDemande + ".");
            });
        } catch (java.io.IOException e) {
            // En cas d'erreur d'accès disque, on considère le PV absent : on ne
            // veut surtout pas accréditer un dossier sans preuve de délibération.
            return false;
        }
    }

    private DemandeAccreditation chargerOuLever(Long idDemande) {
        return demandeRepository.findById(idDemande)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Demande introuvable : " + idDemande));
    }
}
