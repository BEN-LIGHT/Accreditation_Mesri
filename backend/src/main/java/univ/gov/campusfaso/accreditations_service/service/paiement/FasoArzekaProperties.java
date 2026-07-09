package univ.gov.campusfaso.accreditations_service.service.paiement;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Paramètres d'intégration Faso Arzéka, liés depuis le préfixe 'fasoarzeka'
 * (voir application-dev.yml).
 *
 * SÉCURITÉ : apiKey / apiSecret ne portent jamais de valeur par défaut en
 * dur — ils ne sont renseignés que via variables d'environnement.
 */
@Component
@ConfigurationProperties(prefix = "fasoarzeka")
@Getter
@Setter
public class FasoArzekaProperties {

    /** Active le vrai client HTTP (true) ou le client simulé (false). */
    private boolean enabled = false;

    /** URL de base de l'API Faso Arzéka (ex. https://api.fasoarzeka.bf). */
    private String baseUrl;

    /** Identifiant marchand fourni par Faso Arzéka. */
    private String merchantId;

    /** Clé d'API (jamais commitée). */
    private String apiKey;

    /** Secret partagé servant à signer/vérifier les échanges (jamais commité). */
    private String apiSecret;

    /** URL serveur-à-serveur appelée par Faso Arzéka pour confirmer le paiement. */
    private String callbackUrl;

    /** URL frontend de retour du promoteur après paiement. */
    private String returnUrl;

    /** Timeout d'établissement de connexion (ms). */
    private int connectTimeoutMs = 5000;

    /** Timeout de lecture de la réponse (ms). */
    private int readTimeoutMs = 10000;
}
