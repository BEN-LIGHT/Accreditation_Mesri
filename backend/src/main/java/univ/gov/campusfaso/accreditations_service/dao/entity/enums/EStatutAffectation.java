package univ.gov.campusfaso.accreditations_service.dao.entity.enums;

/** Cycle de vie de l'affectation d'un dossier à un commissaire expert. */
public enum EStatutAffectation {
    /** Dossier affecté, analyse approfondie pas encore rendue. */
    EN_ATTENTE,
    /** Le commissaire a soumis son analyse (avis + commentaire). */
    EVALUEE
}
