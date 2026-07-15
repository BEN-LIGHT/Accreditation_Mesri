package univ.gov.campusfaso.dgri_accreditation.service.paiement;

import org.junit.jupiter.api.Test;
import univ.gov.campusfaso.dgri_accreditation.enums.EModePaiement;
import univ.gov.campusfaso.dgri_accreditation.service.paiement.FasoArzekaClient.StatutPaiementExterne;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FasoArzekaMockClientTest {

    private final FasoArzekaMockClient client = new FasoArzekaMockClient();

    @Test
    void initierPaiement_returnsMockReferenceWithoutRedirectionUrl() {
        FasoArzekaClient.ReponseInitiation reponse =
                client.initierPaiement(BigDecimal.valueOf(50000), EModePaiement.MOBILE_MONEY, "DEMANDE-1", "p@bf.bf");

        assertThat(reponse.referenceExterne).startsWith("MOCK-");
        assertThat(reponse.urlRedirection).isNull();
    }

    @Test
    void consulterStatut_referenceInconnue_returnsEnAttente() {
        assertThat(client.consulterStatut("REF-INCONNUE")).isEqualTo(StatutPaiementExterne.EN_ATTENTE);
    }

    @Test
    void consulterStatut_apresInitiation_returnsEnAttente() {
        FasoArzekaClient.ReponseInitiation reponse =
                client.initierPaiement(BigDecimal.TEN, EModePaiement.CARTE_BANCAIRE, "DEMANDE-2", "p2@bf.bf");

        assertThat(client.consulterStatut(reponse.referenceExterne)).isEqualTo(StatutPaiementExterne.EN_ATTENTE);
    }

    @Test
    void simulerValidation_forceStatutValide() {
        FasoArzekaClient.ReponseInitiation reponse =
                client.initierPaiement(BigDecimal.TEN, EModePaiement.MOBILE_MONEY, "DEMANDE-3", "p3@bf.bf");

        client.simulerValidation(reponse.referenceExterne);

        assertThat(client.consulterStatut(reponse.referenceExterne)).isEqualTo(StatutPaiementExterne.VALIDE);
    }
}
