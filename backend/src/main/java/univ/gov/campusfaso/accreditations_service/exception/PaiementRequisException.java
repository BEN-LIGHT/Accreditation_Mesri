package univ.gov.campusfaso.accreditations_service.exception;

/**
 * Levée quand une action exige que les frais d'analyse aient été réglés
 * (paiement au statut VALIDE) alors que ce n'est pas le cas.
 *
 * Implémente la règle métier RG-04 du cahier des charges : l'instruction
 * d'un dossier par la DGRI ne peut démarrer qu'une fois les frais payés.
 */
public class PaiementRequisException extends RuntimeException {

    public PaiementRequisException(String message) {
        super(message);
    }
}
