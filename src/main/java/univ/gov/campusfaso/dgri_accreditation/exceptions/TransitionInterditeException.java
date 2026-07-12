package univ.gov.campusfaso.dgri_accreditation.exceptions;

import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;

/**
 * Levée lorsqu'une transition de statut demandée n'est pas autorisée par
 * la state machine du workflow d'accréditation.
 */
public class TransitionInterditeException extends RuntimeException {

    public TransitionInterditeException(EStatutDemande depuis, EStatutDemande vers) {
        super("Transition interdite : " + depuis + " -> " + vers);
    }
}
