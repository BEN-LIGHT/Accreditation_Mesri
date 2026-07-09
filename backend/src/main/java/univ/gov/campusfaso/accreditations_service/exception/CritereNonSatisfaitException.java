package univ.gov.campusfaso.accreditations_service.exception;

import java.util.List;

/**
 * Levée à la soumission d'une demande lorsque les critères d'éligibilité
 * OBLIGATOIRES ne sont pas satisfaits (cahier des charges RG-03).
 *
 * Porte la liste des critères concernés afin que le promoteur sache
 * précisément ce qu'il doit fournir/corriger.
 */
public class CritereNonSatisfaitException extends RuntimeException {

    private final List<String> criteresManquants;

    public CritereNonSatisfaitException(String message, List<String> criteresManquants) {
        super(message);
        this.criteresManquants = criteresManquants;
    }

    public List<String> getCriteresManquants() {
        return criteresManquants;
    }
}
