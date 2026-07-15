package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArreteTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Arrete arrete = new Arrete();
        arrete.setIdArrete(1L);

        assertThat(arrete.equals(arrete)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Arrete arrete = new Arrete();
        arrete.setIdArrete(1L);

        assertThat(arrete.equals(null)).isFalse();
        assertThat(arrete.equals("not an Arrete")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Arrete arrete1 = new Arrete();
        arrete1.setIdArrete(10L);
        Arrete arrete2 = new Arrete();
        arrete2.setIdArrete(10L);

        assertThat(arrete1).isEqualTo(arrete2);
        assertThat(arrete2).isEqualTo(arrete1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Arrete arrete1 = new Arrete();
        arrete1.setIdArrete(10L);
        Arrete arrete2 = new Arrete();
        arrete2.setIdArrete(20L);

        assertThat(arrete1).isNotEqualTo(arrete2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Arrete arrete1 = new Arrete();
        Arrete arrete2 = new Arrete();
        arrete2.setIdArrete(5L);

        assertThat(arrete1.equals(arrete2)).isFalse();
        assertThat(arrete1.equals(new Arrete())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Arrete arrete1 = new Arrete();
        arrete1.setIdArrete(1L);
        Arrete arrete2 = new Arrete();
        arrete2.setIdArrete(2L);

        assertThat(arrete1.hashCode()).isEqualTo(arrete2.hashCode());
        assertThat(arrete1.hashCode()).isEqualTo(Arrete.class.hashCode());
    }
}
