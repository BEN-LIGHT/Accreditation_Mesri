package univ.gov.campusfaso.accreditations_service.service.paiement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EModePaiement;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vrai client HTTP de l'agrégateur de paiement Faso Arzéka.
 *
 * Actif uniquement lorsque {@code fasoarzeka.enabled=true} (sinon c'est le
 * {@link FasoArzekaMockClient} simulé qui est instancié).
 *
 * ──────────────────────────────────────────────────────────────────────────
 * NOTE D'INTÉGRATION (à confirmer avec la documentation officielle Faso Arzéka)
 * ──────────────────────────────────────────────────────────────────────────
 * Faute de spécification publique, ce client suit le contrat REST TYPIQUE des
 * agrégateurs de paiement. Les points susceptibles de différer sont CENTRALISÉS
 * ci-dessous (constantes CHEMIN_*, CHAMP_*, en-tête de signature, mapping des
 * statuts) afin qu'un ajustement reste trivial une fois la doc disponible :
 *
 *   - Création d'une transaction : POST {baseUrl}{CHEMIN_TRANSACTIONS}
 *       en-têtes : Authorization: Bearer {apiKey}
 *       corps    : { merchantId, amount, currency, channel, reference,
 *                    customerEmail, callbackUrl, returnUrl }
 *       réponse  : { reference|transactionId, paymentUrl|url, status }
 *
 *   - Consultation du statut : GET {baseUrl}{CHEMIN_TRANSACTIONS}/{reference}
 *       réponse : { status }
 *
 *   - Callback signé : HMAC-SHA256(corps_brut, apiSecret) en hexadécimal,
 *       transmis dans l'en-tête {EN_TETE_SIGNATURE}.
 */
@Component
@ConditionalOnProperty(prefix = "fasoarzeka", name = "enabled", havingValue = "true")
public class FasoArzekaHttpClient implements FasoArzekaClient {

    private static final Logger log = LoggerFactory.getLogger(FasoArzekaHttpClient.class);

    // --- Points de contrat à confirmer avec la doc officielle ---
    private static final String CHEMIN_TRANSACTIONS = "/v1/transactions";
    private static final String EN_TETE_SIGNATURE = "X-FasoArzeka-Signature";
    private static final String DEVISE = "XOF"; // Franc CFA BCEAO (FCFA)

    private final FasoArzekaProperties props;
    private final RestTemplate restTemplate;

    public FasoArzekaHttpClient(FasoArzekaProperties props) {
        this.props = props;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.getConnectTimeoutMs());
        factory.setReadTimeout(props.getReadTimeoutMs());
        this.restTemplate = new RestTemplate(factory);

        log.info("Faso Arzéka : client HTTP RÉEL activé (base-url={})", props.getBaseUrl());
    }

    @Override
    @SuppressWarnings("unchecked")
    public ReponseInitiation initierPaiement(BigDecimal montant,
                                             EModePaiement mode,
                                             String referenceInterne,
                                             String emailPromoteur) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("merchantId", props.getMerchantId());
        corps.put("amount", montant);
        corps.put("currency", DEVISE);
        corps.put("channel", canalPour(mode));
        corps.put("reference", referenceInterne);
        corps.put("customerEmail", emailPromoteur);
        corps.put("callbackUrl", props.getCallbackUrl());
        corps.put("returnUrl", props.getReturnUrl());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(props.getApiKey());

        try {
            ResponseEntity<Map> reponse = restTemplate.postForEntity(
                    props.getBaseUrl() + CHEMIN_TRANSACTIONS,
                    new HttpEntity<>(corps, headers),
                    Map.class);

            Map<String, Object> body = reponse.getBody();
            if (body == null) {
                throw new IllegalStateException("Réponse vide de Faso Arzéka à l'initiation.");
            }
            String reference = premierNonNull(body, "reference", "transactionId", "id");
            String urlPaiement = premierNonNull(body, "paymentUrl", "url", "redirectUrl");
            if (reference == null || urlPaiement == null) {
                throw new IllegalStateException(
                        "Réponse Faso Arzéka incomplète (reference/paymentUrl manquants) : " + body);
            }
            return new ReponseInitiation(reference, urlPaiement);
        } catch (RuntimeException e) {
            log.error("Échec de l'initiation du paiement Faso Arzéka : {}", e.getMessage());
            throw new IllegalStateException(
                    "Le service de paiement Faso Arzéka est momentanément indisponible.", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public StatutPaiementExterne consulterStatut(String referenceExterne) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(props.getApiKey());
        try {
            ResponseEntity<Map> reponse = restTemplate.exchange(
                    props.getBaseUrl() + CHEMIN_TRANSACTIONS + "/" + referenceExterne,
                    org.springframework.http.HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class);
            Map<String, Object> body = reponse.getBody();
            String statut = body != null ? premierNonNull(body, "status", "statut", "state") : null;
            return mapperStatut(statut);
        } catch (RuntimeException e) {
            log.warn("Consultation du statut Faso Arzéka impossible ({}) : {}",
                    referenceExterne, e.getMessage());
            return StatutPaiementExterne.EN_ATTENTE;
        }
    }

    @Override
    public boolean callbackEstAuthentique(String corpsBrut, String signatureFournie) {
        if (signatureFournie == null || props.getApiSecret() == null || props.getApiSecret().trim().isEmpty()) {
            return false;
        }
        String attendue = calculerHmacHex(corpsBrut, props.getApiSecret());
        // Comparaison à temps constant pour éviter les attaques temporelles.
        return MessageDigest.isEqual(
                attendue.getBytes(StandardCharsets.UTF_8),
                signatureFournie.trim().getBytes(StandardCharsets.UTF_8));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Mappe le mode interne vers le canal attendu par l'agrégateur. */
    private String canalPour(EModePaiement mode) {
        switch (mode) {
            case MOBILE_MONEY: return "mobile_money";
            case CARTE_BANCAIRE: return "card";
            default: return "mobile_money";
        }
    }

    /** Normalise le statut texte renvoyé par l'agrégateur. */
    private StatutPaiementExterne mapperStatut(String statut) {
        if (statut == null) return StatutPaiementExterne.EN_ATTENTE;
        switch (statut.trim().toUpperCase()) {
            case "SUCCESS":
            case "COMPLETED":
            case "PAID":
            case "VALIDE":
                return StatutPaiementExterne.VALIDE;
            case "FAILED":
            case "CANCELLED":
            case "DECLINED":
            case "ECHOUE":
                return StatutPaiementExterne.ECHOUE;
            default:
                return StatutPaiementExterne.EN_ATTENTE;
        }
    }

    /** Première valeur non nulle parmi plusieurs clés candidates. */
    private String premierNonNull(Map<String, Object> body, String... cles) {
        for (String cle : cles) {
            Object v = body.get(cle);
            if (v != null) return v.toString();
        }
        return null;
    }

    /** HMAC-SHA256 hexadécimal d'un message avec le secret partagé. */
    private String calculerHmacHex(String message, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Calcul HMAC impossible", e);
        }
    }
}
