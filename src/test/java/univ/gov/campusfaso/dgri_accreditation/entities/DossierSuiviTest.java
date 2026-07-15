package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DossierSuiviTest {

    @Test
    void equals_sameReference_returnsTrue() {
        DossierSuivi dossier = new DossierSuivi();
        dossier.setIdDossierSuivi(1L);

        assertThat(dossier.equals(dossier)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        DossierSuivi dossier = new DossierSuivi();
        dossier.setIdDossierSuivi(1L);

        assertThat(dossier.equals(null)).isFalse();
        assertThat(dossier.equals("not a DossierSuivi")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        DossierSuivi dossier1 = new DossierSuivi();
        dossier1.setIdDossierSuivi(10L);
        DossierSuivi dossier2 = new DossierSuivi();
        dossier2.setIdDossierSuivi(10L);

        assertThat(dossier1).isEqualTo(dossier2);
        assertThat(dossier2).isEqualTo(dossier1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        DossierSuivi dossier1 = new DossierSuivi();
        dossier1.setIdDossierSuivi(10L);
        DossierSuivi dossier2 = new DossierSuivi();
        dossier2.setIdDossierSuivi(20L);

        assertThat(dossier1).isNotEqualTo(dossier2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        DossierSuivi dossier1 = new DossierSuivi();
        DossierSuivi dossier2 = new DossierSuivi();
        dossier2.setIdDossierSuivi(5L);

        assertThat(dossier1.equals(dossier2)).isFalse();
        assertThat(dossier1.equals(new DossierSuivi())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        DossierSuivi dossier1 = new DossierSuivi();
        dossier1.setIdDossierSuivi(1L);
        DossierSuivi dossier2 = new DossierSuivi();
        dossier2.setIdDossierSuivi(2L);

        assertThat(dossier1.hashCode()).isEqualTo(dossier2.hashCode());
        assertThat(dossier1.hashCode()).isEqualTo(DossierSuivi.class.hashCode());
    }
}
