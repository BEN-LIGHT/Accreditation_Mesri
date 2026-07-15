package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EtablissementTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Etablissement etablissement = new Etablissement();
        etablissement.setIdEtablissement(1L);

        assertThat(etablissement.equals(etablissement)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Etablissement etablissement = new Etablissement();
        etablissement.setIdEtablissement(1L);

        assertThat(etablissement.equals(null)).isFalse();
        assertThat(etablissement.equals("not an Etablissement")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Etablissement etablissement1 = new Etablissement();
        etablissement1.setIdEtablissement(10L);
        Etablissement etablissement2 = new Etablissement();
        etablissement2.setIdEtablissement(10L);

        assertThat(etablissement1).isEqualTo(etablissement2);
        assertThat(etablissement2).isEqualTo(etablissement1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Etablissement etablissement1 = new Etablissement();
        etablissement1.setIdEtablissement(10L);
        Etablissement etablissement2 = new Etablissement();
        etablissement2.setIdEtablissement(20L);

        assertThat(etablissement1).isNotEqualTo(etablissement2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Etablissement etablissement1 = new Etablissement();
        Etablissement etablissement2 = new Etablissement();
        etablissement2.setIdEtablissement(5L);

        assertThat(etablissement1.equals(etablissement2)).isFalse();
        assertThat(etablissement1.equals(new Etablissement())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Etablissement etablissement1 = new Etablissement();
        etablissement1.setIdEtablissement(1L);
        Etablissement etablissement2 = new Etablissement();
        etablissement2.setIdEtablissement(2L);

        assertThat(etablissement1.hashCode()).isEqualTo(etablissement2.hashCode());
        assertThat(etablissement1.hashCode()).isEqualTo(Etablissement.class.hashCode());
    }
}
