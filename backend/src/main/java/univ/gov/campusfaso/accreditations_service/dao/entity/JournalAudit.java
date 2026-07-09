package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.Instant;

/**
 * Journal d'audit immuable de toutes les actions critiques (cahier §6.3.2).
 *
 * Toute écriture en base sensible (changement de statut, validation,
 * paramétrage) doit produire une ligne ici. Les lignes ne sont JAMAIS
 * mises à jour ni supprimées : c'est volontaire pour la traçabilité.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "journal_audit")
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_journal_audit")
    private Long idJournalAudit;

    /** Horodatage de l'action. */
    @Column(name = "date_action", nullable = false)
    private Instant dateAction = Instant.now();

    /** Login de l'utilisateur (issu du token Keycloak). */
    @Column(name = "acteur", nullable = false, length = 100)
    private String acteur;

    /** Code court de l'action (ex : DEMANDE_VALIDEE, CRITERE_MODIFIE). */
    @Column(name = "action", nullable = false, length = 100)
    private String action;

    /** Nom de l'entité ciblée (ex : DemandeAccreditation). */
    @Column(name = "entite", length = 100)
    private String entite;

    /** Identifiant de l'entité ciblée. */
    @Column(name = "entite_id")
    private Long entiteId;

    /** Détails libres en JSON ou texte (ancienne valeur, motif, etc.). */
    @Column(name = "details", length = 2000)
    private String details;

    /** Valeur avant modification, si applicable. */
    @Column(name = "old_value", length = 2000)
    private String oldValue;

    /** Valeur après modification, si applicable. */
    @Column(name = "new_value", length = 2000)
    private String newValue;

    /** Adresse IP de la requête HTTP à l'origine de l'action (best-effort). */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
}
