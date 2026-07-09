package univ.gov.campusfaso.accreditations_service.exception;

/**
 * Levée lorsqu'on tente d'accréditer un dossier (décision favorable) sans
 * que le procès-verbal (PV) de délibération de la commission ait été déposé.
 *
 * Implémente la règle métier RG-07 : une accréditation doit être adossée au
 * document officiel de délibération.
 */
public class PvRequisException extends RuntimeException {

    public PvRequisException(String message) {
        super(message);
    }
}
