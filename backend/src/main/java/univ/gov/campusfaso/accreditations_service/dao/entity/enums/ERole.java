package univ.gov.campusfaso.accreditations_service.dao.entity.enums;

/**
 * Rôles utilisateurs de la plateforme d'accréditation (cahier §2).
 *
 * Mappés aux groupes Keycloak du même nom.
 */
public enum ERole {
    /** Administrateur DGRI : paramétrage, gestion des comptes, supervision. */
    ADMIN,
    /** Agent instructeur DGRI : instruit les dossiers, upload des résultats, déclenche la génération de l'arrêté. */
    AGENT_INSTRUCTEUR,
    /** Promoteur : responsable d'établissement qui dépose une demande. */
    PROMOTEUR
}
