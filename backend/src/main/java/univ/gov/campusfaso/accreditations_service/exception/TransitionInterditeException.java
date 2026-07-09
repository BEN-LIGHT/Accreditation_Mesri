package univ.gov.campusfaso.accreditations_service.exception;

import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;

/**
 * Levée lorsqu'une transition de statut demandée n'est pas autorisée par
 * la state machine du workflow d'accréditation.
 */
public class TransitionInterditeException extends RuntimeException {

    public TransitionInterditeException(EStatutDemande depuis, EStatutDemande vers) {
        super("Transition interdite : " + depuis + " -> " + vers);
    }
}
