package univ.gov.campusfaso.accreditations_service.service.paiement;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EModePaiement;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implémentation SIMULÉE de {@link FasoArzekaClient}, active uniquement quand
 * {@code fasoarzeka.enabled} est false ou absent (cas du développement).
 *
 * - initierPaiement     : retourne une référence UUID et stocke le statut EN_ATTENTE.
 * - consulterStatut     : retourne le statut stocké.
 *
 * Permet d'avancer sur le workflow end-to-end sans dépendre de l'API réelle.
 * Le vrai client HTTP ({@link FasoArzekaHttpClient}) prend le relais dès que
 * {@code fasoarzeka.enabled=true}.
 */
@Component
@ConditionalOnProperty(prefix = "fasoarzeka", name = "enabled", havingValue = "false", matchIfMissing = true)
public class FasoArzekaMockClient implements FasoArzekaClient {

    /** Stockage en mémoire des paiements simulés. */
    private final ConcurrentHashMap<String, StatutPaiementExterne> etatParReference = new ConcurrentHashMap<>();

    @Override
    public ReponseInitiation initierPaiement(BigDecimal montant,
                                             EModePaiement mode,
                                             String referenceInterne,
                                             String emailPromoteur) {
        String reference = "MOCK-" + UUID.randomUUID();
        etatParReference.put(reference, StatutPaiementExterne.EN_ATTENTE);
        // urlRedirection = null : aucune page de paiement hébergée en mode
        // simulé. Le frontend détecte ce null et bascule sur l'endpoint
        // /simuler (validation immédiate) au lieu d'une redirection externe.
        return new ReponseInitiation(reference, null);
    }

    @Override
    public StatutPaiementExterne consulterStatut(String referenceExterne) {
        return etatParReference.getOrDefault(referenceExterne, StatutPaiementExterne.EN_ATTENTE);
    }

    /** Méthode utilitaire pour les tests : force le passage à VALIDE. */
    public void simulerValidation(String referenceExterne) {
        etatParReference.put(referenceExterne, StatutPaiementExterne.VALIDE);
    }
}
