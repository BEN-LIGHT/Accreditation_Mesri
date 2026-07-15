package univ.gov.campusfaso.dgri_accreditation.service.paiement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import univ.gov.campusfaso.dgri_accreditation.enums.EModePaiement;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FasoArzekaHttpClientTest {

    @Mock
    private RestTemplate restTemplate;

    private FasoArzekaProperties props;
    private FasoArzekaHttpClient client;

    @BeforeEach
    void setUp() {
        props = new FasoArzekaProperties();
        props.setBaseUrl("http://api.fasoarzeka.test");
        props.setMerchantId("MARCHAND-1");
        props.setApiKey("api-key-1");
        props.setApiSecret("api-secret-1");
        props.setCallbackUrl("http://retour/callback");
        props.setReturnUrl("http://retour/frontend");

        client = new FasoArzekaHttpClient(props);
        ReflectionTestUtils.setField(client, "restTemplate", restTemplate);
    }

    @SuppressWarnings("unchecked")
    private void stubExchange(ResponseEntity<Map<String, Object>> reponse) {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(reponse);
    }

    private Map<String, Object> corpsAvec(Object... clesValeurs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < clesValeurs.length; i += 2) {
            map.put((String) clesValeurs[i], clesValeurs[i + 1]);
        }
        return map;
    }

    // ------------------------------------------------------------------
    // initierPaiement
    // ------------------------------------------------------------------

    @Test
    void initierPaiement_reponseAvecClesPrincipales_retourneReferenceEtUrl() {
        stubExchange(ResponseEntity.ok(corpsAvec("reference", "REF-1", "paymentUrl", "http://pay/1")));

        FasoArzekaClient.ReponseInitiation reponse = client.initierPaiement(
                BigDecimal.valueOf(50000), EModePaiement.MOBILE_MONEY, "DEMANDE-1", "promoteur@mesri.bf");

        assertThat(reponse.referenceExterne).isEqualTo("REF-1");
        assertThat(reponse.urlRedirection).isEqualTo("http://pay/1");
    }

    @Test
    void initierPaiement_reponseAvecClesDeRepli_utiliseTransactionIdEtRedirectUrl() {
        stubExchange(ResponseEntity.ok(corpsAvec("transactionId", "REF-2", "redirectUrl", "http://pay/2")));

        FasoArzekaClient.ReponseInitiation reponse = client.initierPaiement(
                BigDecimal.valueOf(50000), EModePaiement.CARTE_BANCAIRE, "DEMANDE-2", "p@bf.bf");

        assertThat(reponse.referenceExterne).isEqualTo("REF-2");
        assertThat(reponse.urlRedirection).isEqualTo("http://pay/2");
    }

    @Test
    void initierPaiement_corpsReponseNull_lanceIllegalStateExceptionEnveloppeeAvecCauseVide() {
        stubExchange(ResponseEntity.ok(null));

        assertThatThrownBy(() -> client.initierPaiement(
                BigDecimal.TEN, EModePaiement.MOBILE_MONEY, "DEMANDE-3", "p@bf.bf"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("indisponible")
                .cause()
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("vide");
    }

    @Test
    void initierPaiement_reponseIncomplete_lanceIllegalStateExceptionEnveloppeeAvecCauseIncomplete() {
        stubExchange(ResponseEntity.ok(corpsAvec("status", "PENDING")));

        assertThatThrownBy(() -> client.initierPaiement(
                BigDecimal.TEN, EModePaiement.MOBILE_MONEY, "DEMANDE-4", "p@bf.bf"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("indisponible")
                .cause()
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("incomplète");
    }

    @SuppressWarnings("unchecked")
    @Test
    void initierPaiement_restTemplateLanceException_estEnveloppeeEnIllegalStateException() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("service indisponible"));

        assertThatThrownBy(() -> client.initierPaiement(
                BigDecimal.TEN, EModePaiement.MOBILE_MONEY, "DEMANDE-5", "p@bf.bf"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("indisponible")
                .hasCauseInstanceOf(RestClientException.class);
    }

    @SuppressWarnings("unchecked")
    @Test
    void initierPaiement_modeMobileMoney_envoieCanalMobileMoney() {
        stubExchange(ResponseEntity.ok(corpsAvec("reference", "R", "paymentUrl", "U")));

        client.initierPaiement(BigDecimal.TEN, EModePaiement.MOBILE_MONEY, "D", "p@bf.bf");

        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);
        org.mockito.Mockito.verify(restTemplate).exchange(anyString(), eq(HttpMethod.POST), captor.capture(), any(ParameterizedTypeReference.class));
        Map<String, Object> corps = (Map<String, Object>) captor.getValue().getBody();
        assertThat(corps).containsEntry("channel", "mobile_money");
    }

    @SuppressWarnings("unchecked")
    @Test
    void initierPaiement_modeCarteBancaire_envoieCanalCard() {
        stubExchange(ResponseEntity.ok(corpsAvec("reference", "R", "paymentUrl", "U")));

        client.initierPaiement(BigDecimal.TEN, EModePaiement.CARTE_BANCAIRE, "D", "p@bf.bf");

        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);
        org.mockito.Mockito.verify(restTemplate).exchange(anyString(), eq(HttpMethod.POST), captor.capture(), any(ParameterizedTypeReference.class));
        Map<String, Object> corps = (Map<String, Object>) captor.getValue().getBody();
        assertThat(corps).containsEntry("channel", "card");
    }

    // ------------------------------------------------------------------
    // consulterStatut
    // ------------------------------------------------------------------

    @Test
    void consulterStatut_statusSuccess_retourneValide() {
        stubExchange(ResponseEntity.ok(corpsAvec("status", "SUCCESS")));

        assertThat(client.consulterStatut("REF-1")).isEqualTo(FasoArzekaClient.StatutPaiementExterne.VALIDE);
    }

    @Test
    void consulterStatut_statutFailed_retourneEchoue() {
        stubExchange(ResponseEntity.ok(corpsAvec("statut", "FAILED")));

        assertThat(client.consulterStatut("REF-2")).isEqualTo(FasoArzekaClient.StatutPaiementExterne.ECHOUE);
    }

    @Test
    void consulterStatut_stateCancelled_retourneEchoue() {
        stubExchange(ResponseEntity.ok(corpsAvec("state", "cancelled")));

        assertThat(client.consulterStatut("REF-3")).isEqualTo(FasoArzekaClient.StatutPaiementExterne.ECHOUE);
    }

    @Test
    void consulterStatut_statusInconnu_retourneEnAttente() {
        stubExchange(ResponseEntity.ok(corpsAvec("status", "PENDING")));

        assertThat(client.consulterStatut("REF-4")).isEqualTo(FasoArzekaClient.StatutPaiementExterne.EN_ATTENTE);
    }

    @Test
    void consulterStatut_corpsSansAucuneCleReconnue_retourneEnAttente() {
        stubExchange(ResponseEntity.ok(corpsAvec("autreChamp", "xyz")));

        assertThat(client.consulterStatut("REF-5")).isEqualTo(FasoArzekaClient.StatutPaiementExterne.EN_ATTENTE);
    }

    @Test
    void consulterStatut_corpsReponseNull_retourneEnAttente() {
        stubExchange(ResponseEntity.ok(null));

        assertThat(client.consulterStatut("REF-6")).isEqualTo(FasoArzekaClient.StatutPaiementExterne.EN_ATTENTE);
    }

    @SuppressWarnings("unchecked")
    @Test
    void consulterStatut_restTemplateLanceException_retourneEnAttente() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), any(ParameterizedTypeReference.class)))
                .thenThrow(new RestClientException("timeout"));

        assertThat(client.consulterStatut("REF-7")).isEqualTo(FasoArzekaClient.StatutPaiementExterne.EN_ATTENTE);
    }

    // ------------------------------------------------------------------
    // callbackEstAuthentique
    // ------------------------------------------------------------------

    @Test
    void callbackEstAuthentique_signatureNull_retourneFalse() {
        assertThat(client.callbackEstAuthentique("corps", null)).isFalse();
    }

    @Test
    void callbackEstAuthentique_apiSecretNull_retourneFalse() {
        props.setApiSecret(null);

        assertThat(client.callbackEstAuthentique("corps", "signature")).isFalse();
    }

    @Test
    void callbackEstAuthentique_apiSecretBlanc_retourneFalse() {
        props.setApiSecret("   ");

        assertThat(client.callbackEstAuthentique("corps", "signature")).isFalse();
    }

    @Test
    void callbackEstAuthentique_signatureValide_retourneTrue() throws Exception {
        String signatureAttendue = hmacHex("corps-brut", "api-secret-1");

        assertThat(client.callbackEstAuthentique("corps-brut", signatureAttendue)).isTrue();
    }

    @Test
    void callbackEstAuthentique_signatureInvalide_retourneFalse() {
        assertThat(client.callbackEstAuthentique("corps-brut", "0000invalide")).isFalse();
    }

    private String hmacHex(String message, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            hex.append(Character.forDigit((b >> 4) & 0xF, 16));
            hex.append(Character.forDigit(b & 0xF, 16));
        }
        return hex.toString();
    }
}
