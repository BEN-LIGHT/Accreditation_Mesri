package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Objet de transport (DTO) des données du tableau de bord.
 *
 * Ce n'est PAS une entité : il n'est lié à aucune table. Il agrège des
 * chiffres calculés par le service pour les renvoyer au frontend en un seul
 * appel.
 *
 * Le même DTO sert au promoteur et à l'agent ; seule la PORTÉE des chiffres
 * change (ses demandes vs toute la file). Le champ {@code portee} permet au
 * frontend de savoir laquelle afficher.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableauDeBordDTO {

    /**
     * Périmètre des chiffres, pour l'affichage côté frontend.
     * Ex. "MES_DEMANDES" (promoteur) ou "TOUTES_LES_DEMANDES" (agent/admin).
     */
    private String portee;

    /** Nombre total de demandes prises en compte dans cette portée. */
    private long total;

    /**
     * Combien de demandes dans chaque statut.
     * Clé = statut (BROUILLON, SOUMISE, ...), valeur = nombre de demandes.
     * Un statut sans aucune demande peut être absent de la map (= 0).
     */
    private Map<EStatutDemande, Long> repartitionParStatut;

    /**
     * Notifications récentes du promoteur (vide pour agent/admin, dont le
     * tableau de bord n'affiche pas de notifications personnelles).
     */
    private List<NotificationResumeDTO> notificationsRecentes;

    /**
     * Demandes les plus récentes du périmètre (les siennes pour le promoteur,
     * la file pour l'agent), pour le tableau « demandes récentes ».
     */
    private List<DemandeResumeDTO> demandesRecentes;

    /**
     * Évolution mensuelle du nombre de demandes créées (12 derniers mois).
     * Utilisé pour le graphique en barres du tableau de bord admin.
     * Vide pour le promoteur (non pertinent sur ses seules demandes).
     */
    private List<EvolutionMensuelleDTO> evolutionMensuelle;

    /**
     * KPI d'activité par commissaire (portée ADMIN / AGENT_INSTRUCTEUR
     * uniquement) : nombre de dossiers affectés, évalués, taux d'évaluation.
     * Vide pour les autres portées.
     */
    private List<CommissaireKpiDTO> kpiCommissaires = Collections.emptyList();

    /**
     * Nombre total de dossiers affectés au commissaire connecté
     * (portée MES_DOSSIERS_ASSIGNES uniquement).
     */
    private long totalAffectations;

    /** Dossiers affectés au commissaire encore en attente d'analyse. */
    private long affectationsEnAttente;

    /** Dossiers affectés au commissaire déjà évalués. */
    private long affectationsEvaluees;

    /** Répartition des avis rendus par le commissaire (FAVORABLE / DEFAVORABLE). */
    private Map<EAvis, Long> repartitionParAvis = Collections.emptyMap();
}
