package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QrCodeServiceTest {

    private final QrCodeService qrCodeService = new QrCodeService();

    @Test
    void genererPng_validContent_returnsNonEmptyPngBytes() {
        byte[] png = qrCodeService.genererPng("https://verification.dgri.bf?numero=BUR-RES-2026-0001");

        assertThat(png).isNotEmpty();
        // Signature PNG standard : 0x89 'P' 'N' 'G'
        assertThat(png[1]).isEqualTo((byte) 'P');
        assertThat(png[2]).isEqualTo((byte) 'N');
        assertThat(png[3]).isEqualTo((byte) 'G');
    }

    @Test
    void genererPng_contentExceedingQrCapacity_throwsIllegalStateException() {
        String contenuTropLong = "a".repeat(5000);

        assertThatThrownBy(() -> qrCodeService.genererPng(contenuTropLong))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Echec de la generation du QR Code");
    }
}
