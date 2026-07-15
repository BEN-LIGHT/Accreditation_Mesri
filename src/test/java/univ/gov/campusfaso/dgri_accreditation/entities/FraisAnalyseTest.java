package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FraisAnalyseTest {

    @Test
    void equals_sameReference_returnsTrue() {
        FraisAnalyse frais = new FraisAnalyse();
        frais.setIdFraisAnalyse(1L);

        assertThat(frais.equals(frais)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        FraisAnalyse frais = new FraisAnalyse();
        frais.setIdFraisAnalyse(1L);

        assertThat(frais.equals(null)).isFalse();
        assertThat(frais.equals("not a FraisAnalyse")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        FraisAnalyse frais1 = new FraisAnalyse();
        frais1.setIdFraisAnalyse(10L);
        FraisAnalyse frais2 = new FraisAnalyse();
        frais2.setIdFraisAnalyse(10L);

        assertThat(frais1).isEqualTo(frais2);
        assertThat(frais2).isEqualTo(frais1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        FraisAnalyse frais1 = new FraisAnalyse();
        frais1.setIdFraisAnalyse(10L);
        FraisAnalyse frais2 = new FraisAnalyse();
        frais2.setIdFraisAnalyse(20L);

        assertThat(frais1).isNotEqualTo(frais2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        FraisAnalyse frais1 = new FraisAnalyse();
        FraisAnalyse frais2 = new FraisAnalyse();
        frais2.setIdFraisAnalyse(5L);

        assertThat(frais1.equals(frais2)).isFalse();
        assertThat(frais1.equals(new FraisAnalyse())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        FraisAnalyse frais1 = new FraisAnalyse();
        frais1.setIdFraisAnalyse(1L);
        FraisAnalyse frais2 = new FraisAnalyse();
        frais2.setIdFraisAnalyse(2L);

        assertThat(frais1.hashCode()).isEqualTo(frais2.hashCode());
        assertThat(frais1.hashCode()).isEqualTo(FraisAnalyse.class.hashCode());
    }
}
