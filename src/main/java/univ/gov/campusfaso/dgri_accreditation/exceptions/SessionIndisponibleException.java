package univ.gov.campusfaso.dgri_accreditation.exceptions;

/**
 * Levée quand aucune session d'accréditation n'est actuellement OUVERTE,
 * alors qu'une opération (dépôt d'un dossier) exige d'être rattachée à une
 * session active. Évite qu'un dossier soit créé sans session (ce qui
 * violerait la contrainte NOT NULL id_session en base, avec un 500 brut) ou
 * rattaché par erreur à une session déjà fermée.
 */
public class SessionIndisponibleException extends RuntimeException {

    public SessionIndisponibleException(String message) {
        super(message);
    }
}
