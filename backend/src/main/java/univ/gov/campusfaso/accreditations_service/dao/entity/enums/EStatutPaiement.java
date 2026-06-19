package univ.gov.campusfaso.accreditations_service.dao.entity.enums;

/** Étapes du cycle de vie d'un paiement Faso Arzéka. */
public enum EStatutPaiement {
    /** Paiement initié, en attente de confirmation par le fournisseur. */
    EN_ATTENTE,
    /** Paiement confirmé par le fournisseur (callback OK). */
    VALIDE,
    /** Paiement refusé ou abandonné. */
    ECHOUE
}
