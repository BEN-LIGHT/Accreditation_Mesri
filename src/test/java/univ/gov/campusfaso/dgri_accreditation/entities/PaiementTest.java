package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PaiementTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(1L);

        assertThat(paiement.equals(paiement)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(1L);

        assertThat(paiement.equals(null)).isFalse();
        assertThat(paiement.equals("not a Paiement")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Paiement paiement1 = new Paiement();
        paiement1.setIdPaiement(10L);
        Paiement paiement2 = new Paiement();
        paiement2.setIdPaiement(10L);

        assertThat(paiement1).isEqualTo(paiement2);
        assertThat(paiement2).isEqualTo(paiement1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Paiement paiement1 = new Paiement();
        paiement1.setIdPaiement(10L);
        Paiement paiement2 = new Paiement();
        paiement2.setIdPaiement(20L);

        assertThat(paiement1).isNotEqualTo(paiement2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Paiement paiement1 = new Paiement();
        Paiement paiement2 = new Paiement();
        paiement2.setIdPaiement(5L);

        assertThat(paiement1.equals(paiement2)).isFalse();
        assertThat(paiement1.equals(new Paiement())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Paiement paiement1 = new Paiement();
        paiement1.setIdPaiement(1L);
        Paiement paiement2 = new Paiement();
        paiement2.setIdPaiement(2L);

        assertThat(paiement1.hashCode()).isEqualTo(paiement2.hashCode());
        assertThat(paiement1.hashCode()).isEqualTo(Paiement.class.hashCode());
    }
}
