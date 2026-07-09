package univ.gov.campusfaso.accreditations_service.service.paiement;

import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EModePaiement;

import java.math.BigDecimal;

/**
 * Contrat d'intégration avec l'agrégateur de paiement Faso Arzéka.
 *
 * IMPORTANT : ce contrat est volontairement minimal et indépendant de
 * l'API réelle de Faso Arzéka, qui doit être fournie par le commanditaire.
 * L'implémentation actuelle (FasoArzekaMockClient) est un stub local
 * destiné aux tests. À remplacer par un client HTTP réel une fois la doc
 * de Faso Arzéka disponible (endpoints, signature des requêtes, etc.).
 */
public interface FasoArzekaClient {

    /**
     * Demande l'initiation d'un paiement auprès de Faso Arzéka.
     *
     * @return les informations à transmettre au promoteur pour finaliser
     *         le paiement (référence + URL de redirection).
     */
    ReponseInitiation initierPaiement(BigDecimal montant,
                                      EModePaiement mode,
                                      String referenceInterne,
                                      String emailPromoteur);

    /**
     * Interroge Faso Arzéka pour connaître l'état réel d'un paiement.
     * Sert notamment en cas de callback manqué.
     */
    StatutPaiementExterne consulterStatut(String referenceExterne);

    /**
     * Vérifie l'authenticité d'un callback reçu de Faso Arzéka à partir du
     * corps brut de la requête et de la signature transmise (en-tête).
     *
     * Par défaut (client simulé) : toujours authentique. Le vrai client
     * recalcule un HMAC à partir du secret partagé et le compare.
     */
    default boolean callbackEstAuthentique(String corpsBrut, String signatureFournie) {
        return true;
    }

    /** Réponse à l'initiation d'un paiement. */
    final class ReponseInitiation {
        public final String referenceExterne;
        public final String urlRedirection;

        public ReponseInitiation(String referenceExterne, String urlRedirection) {
            this.referenceExterne = referenceExterne;
            this.urlRedirection = urlRedirection;
        }
    }

    /** État renvoyé par l'agrégateur. */
    enum StatutPaiementExterne {
        EN_ATTENTE, VALIDE, ECHOUE
    }
}
