package univ.gov.campusfaso.accreditations_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.accreditations_service.dao.entity.AffectationDossier;
import univ.gov.campusfaso.accreditations_service.dao.entity.DemandeAccreditation;
import univ.gov.campusfaso.accreditations_service.dao.entity.Notification;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutAffectation;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;
import univ.gov.campusfaso.accreditations_service.dao.repository.AffectationDossierRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.CommissaireExpertRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.DemandeAccreditationRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.NotificationRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.UserRepository;
import univ.gov.campusfaso.accreditations_service.dto.CommissaireKpiDTO;
import univ.gov.campusfaso.accreditations_service.dto.DemandeResumeDTO;
import univ.gov.campusfaso.accreditations_service.dto.EvolutionMensuelleDTO;
import univ.gov.campusfaso.accreditations_service.dto.NotificationResumeDTO;
import univ.gov.campusfaso.accreditations_service.dto.TableauDeBordDTO;
import univ.gov.campusfaso.accreditations_service.service.TableauDeBordService;
import univ.gov.campusfaso.accreditations_service.utils.DateFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implémentation du tableau de bord (option A : comptage en Java).
 *
 * Le périmètre des chiffres dépend du rôle lu dans le contexte de sécurité :
 *  - PROMOTEUR (et rien d'autre) : ses propres demandes, filtrées par email.
 *  - AGENT_INSTRUCTEUR / ADMIN   : toutes les demandes.
 *  - Aucune authentification (mode dev sans Keycloak) : toutes les demandes,
 *    pour rester testable via Postman.
 */
@Service
@RequiredArgsConstructor
public class TableauDeBordServiceImpl implements TableauDeBordService {

    private static final String ROLE_PROMOTEUR = "ROLE_PROMOTEUR";
    private static final String ROLE_AGENT = "ROLE_AGENT_INSTRUCTEUR";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_COMMISSAIRE = "ROLE_COMMISSAIRE_EXPERT";

    private final DemandeAccreditationRepository demandeRepository;
    private final NotificationRepository notificationRepository;
    private final DateFormatter dateFormatter;
    private final AffectationDossierRepository affectationDossierRepository;
    private final CommissaireExpertRepository commissaireExpertRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public TableauDeBordDTO obtenirTableauDeBord() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        boolean estAgentOuAdmin = aRole(auth, ROLE_AGENT) || aRole(auth, ROLE_ADMIN);
        boolean estPromoteur = aRole(auth, ROLE_PROMOTEUR);
        boolean estCommissaire = aRole(auth, ROLE_COMMISSAIRE);

        List<DemandeAccreditation> demandes;
        String portee;
        List<NotificationResumeDTO> notifications;
        List<AffectationDossier> mesAffectations = Collections.emptyList();

        if (estPromoteur && !estAgentOuAdmin && !estCommissaire) {
            // Promoteur "pur" : on ne montre que SES demandes et SES notifications.
            String email = emailCourant(auth);
            demandes = (email == null) ? Collections.emptyList()
                    : demandeRepository.findByPromoteur_Email(email);
            notifications = (email == null) ? Collections.emptyList()
                    : notificationsRecentes(email);
            portee = "MES_DEMANDES";
        } else if (estCommissaire && !estAgentOuAdmin) {
            // Commissaire expert "pur" : ses dossiers affectés pour analyse approfondie.
            String email = emailCourant(auth);
            mesAffectations = (email == null) ? Collections.emptyList() : affectationsDuCommissaire(email);
            demandes = mesAffectations.stream()
                    .map(AffectationDossier::getDemandeAccreditation)
                    .collect(Collectors.toList());
            notifications = Collections.emptyList();
            portee = "MES_DOSSIERS_ASSIGNES";
        } else {
            // Agent, admin, ou requête non authentifiée (dev) : toute la file,
            // sans notifications personnelles (fonctionnalité côté promoteur).
            demandes = demandeRepository.findAll();
            notifications = Collections.emptyList();
            portee = "TOUTES_LES_DEMANDES";
        }

        TableauDeBordDTO dto = new TableauDeBordDTO();
        dto.setPortee(portee);
        dto.setTotal(demandes.size());
        dto.setRepartitionParStatut(compterParStatut(demandes));
        dto.setNotificationsRecentes(notifications);
        dto.setDemandesRecentes(demandesRecentes(demandes));
        // Évolution mensuelle uniquement pour l'admin/agent (pas de sens sur les demandes d'un seul promoteur).
        if (estAgentOuAdmin) {
            dto.setEvolutionMensuelle(evolutionMensuelle());
            dto.setKpiCommissaires(kpiParCommissaire());
        } else {
            dto.setEvolutionMensuelle(Collections.emptyList());
        }
        if ("MES_DOSSIERS_ASSIGNES".equals(portee)) {
            dto.setTotalAffectations(mesAffectations.size());
            dto.setAffectationsEnAttente(mesAffectations.stream()
                    .filter(a -> a.getStatutAffectation() == EStatutAffectation.EN_ATTENTE).count());
            dto.setAffectationsEvaluees(mesAffectations.stream()
                    .filter(a -> a.getStatutAffectation() == EStatutAffectation.EVALUEE).count());
            dto.setRepartitionParAvis(mesAffectations.stream()
                    .filter(a -> a.getAvis() != null)
                    .collect(Collectors.groupingBy(AffectationDossier::getAvis, Collectors.counting())));
        }
        return dto;
    }

    /** Dossiers affectés au commissaire dont l'email JWT correspond au compte connecté. */
    private List<AffectationDossier> affectationsDuCommissaire(String email) {
        return userRepository.findByEmail(email)
                .map(user -> affectationDossierRepository.findByCommissaireExpertIdOrderByDateAffectationDesc(user.getId()))
                .orElse(Collections.emptyList());
    }

    /** KPI d'activité de chaque commissaire (nb affectés, nb évalués, taux), pour l'admin/agent. */
    private List<CommissaireKpiDTO> kpiParCommissaire() {
        return commissaireExpertRepository.findAll().stream()
                .map(commissaire -> {
                    long nbAffectations = affectationDossierRepository.countByCommissaireExpertId(commissaire.getId());
                    long nbEvaluees = affectationDossierRepository
                            .countByCommissaireExpertIdAndStatutAffectation(commissaire.getId(), EStatutAffectation.EVALUEE);
                    double taux = nbAffectations == 0 ? 0.0 : (100.0 * nbEvaluees / nbAffectations);
                    return new CommissaireKpiDTO(commissaire.getId(), commissaire.getSpecialite(),
                            nbAffectations, nbEvaluees, taux);
                })
                .collect(Collectors.toList());
    }

    /** Les 5 demandes les plus récentes (par date de création), en DTO léger. */
    private List<DemandeResumeDTO> demandesRecentes(List<DemandeAccreditation> demandes) {
        return demandes.stream()
                .sorted(Comparator.comparing(
                        DemandeAccreditation::getCreatedDate,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(5)
                .map(this::toResume)
                .collect(Collectors.toList());
    }

    private DemandeResumeDTO toResume(DemandeAccreditation d) {
        DemandeResumeDTO r = new DemandeResumeDTO();
        r.setIdDemande(d.getIdDemandeAccreditation());
        r.setLibelle(d.getLibelleDemande());
        if (d.getTypeDemande() != null) {
            r.setType(d.getTypeDemande().getLibelleTypeDemande());
        }
        r.setDateDepot(dateFormatter.getInstantDateString(d.getDateSoumission()));
        r.setStatut(d.getStatutDemande());
        if (d.getSessionAccreditation() != null) {
            r.setSession(new univ.gov.campusfaso.accreditations_service.dto.SessionResumeDTO(
                    d.getSessionAccreditation().getIdSession(),
                    d.getSessionAccreditation().getLibelleSession()));
        }
        return r;
    }

    /** Mappe les 20 dernières notifications du promoteur vers des DTO légers. */
    private List<NotificationResumeDTO> notificationsRecentes(String email) {
        List<Notification> notifications =
                notificationRepository.findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc(email);
        List<NotificationResumeDTO> resumes = new ArrayList<>();
        for (Notification n : notifications) {
            NotificationResumeDTO dto = new NotificationResumeDTO();
            dto.setIdNotification(n.getIdNotification());
            dto.setMessage(n.getMessage());
            dto.setDateEnvoiString(dateFormatter.getInstantDateString(n.getDateEnvoi()));
            if (n.getTypeNotification() != null) {
                dto.setType(n.getTypeNotification().getLibelleTypeNotification());
            }
            if (n.getDemandeAccreditation() != null) {
                dto.setIdDemande(n.getDemandeAccreditation().getIdDemandeAccreditation());
                dto.setLibelleDemande(n.getDemandeAccreditation().getLibelleDemande());
            }
            resumes.add(dto);
        }
        return resumes;
    }

    /**
     * Regroupe les demandes par statut. Tous les statuts de l'enum sont
     * initialisés à 0 pour que le frontend reçoive toujours les mêmes clés
     * (pas de "trou" pour un statut sans demande).
     */
    private Map<EStatutDemande, Long> compterParStatut(List<DemandeAccreditation> demandes) {
        Map<EStatutDemande, Long> repartition = new EnumMap<>(EStatutDemande.class);
        for (EStatutDemande statut : EStatutDemande.values()) {
            repartition.put(statut, 0L);
        }
        for (DemandeAccreditation demande : demandes) {
            EStatutDemande statut = demande.getStatutDemande();
            if (statut != null) {
                repartition.merge(statut, 1L, Long::sum);
            }
        }
        return repartition;
    }

    /** Construit la liste des points d'évolution mensuelle (12 derniers mois). */
    private List<EvolutionMensuelleDTO> evolutionMensuelle() {
        List<Object[]> rows = demandeRepository.countParMoisDerniers12Mois();
        List<EvolutionMensuelleDTO> result = new ArrayList<>();
        for (Object[] row : rows) {
            result.add(new EvolutionMensuelleDTO((String) row[0], ((Number) row[1]).longValue()));
        }
        return result;
    }

    /** Vrai si l'utilisateur courant porte l'autorité (rôle) demandée. */
    private boolean aRole(Authentication auth, String role) {
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> role.equals(a.getAuthority()));
    }

    /**
     * Email de l'utilisateur connecté, lu depuis le JWT (claim "email", sinon
     * "preferred_username"). Renvoie null si pas d'authentification exploitable.
     */
    private String emailCourant(Authentication auth) {
        if (auth == null) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof Jwt) {
            Jwt jwt = (Jwt) principal;
            String email = jwt.getClaimAsString("email");
            if (email != null && !email.isEmpty()) {
                return email;
            }
            return jwt.getClaimAsString("preferred_username");
        }
        String name = auth.getName();
        return (name == null || name.isEmpty()) ? null : name;
    }
}
