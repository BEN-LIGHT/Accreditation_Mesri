package univ.gov.campusfaso.accreditations_service.exception;

/**
 * Levée quand un commissaire tente d'évaluer un dossier qui n'est plus au
 * statut EN_EVALUATION (déjà traité entre-temps par un autre commissaire, ou
 * par le chemin agent existant). Conséquence directe du choix "un seul
 * commissaire suffit à décider" combiné à la notification broadcast vers
 * tous les commissaires actifs : plusieurs commissaires peuvent voir le même
 * dossier, mais un seul avis doit être retenu.
 */
public class DossierDejaTraiteException extends RuntimeException {

    public DossierDejaTraiteException(String message) {
        super(message);
    }
}
