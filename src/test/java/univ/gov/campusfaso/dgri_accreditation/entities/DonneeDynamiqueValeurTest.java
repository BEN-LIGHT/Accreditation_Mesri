package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DonneeDynamiqueValeurTest {

    @Test
    void equals_sameReference_returnsTrue() {
        DonneeDynamiqueValeur valeur = new DonneeDynamiqueValeur();
        valeur.setIdDonneeDynamiqueValeur(1L);

        assertThat(valeur.equals(valeur)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        DonneeDynamiqueValeur valeur = new DonneeDynamiqueValeur();
        valeur.setIdDonneeDynamiqueValeur(1L);

        assertThat(valeur.equals(null)).isFalse();
        assertThat(valeur.equals("not a DonneeDynamiqueValeur")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        DonneeDynamiqueValeur valeur1 = new DonneeDynamiqueValeur();
        valeur1.setIdDonneeDynamiqueValeur(10L);
        DonneeDynamiqueValeur valeur2 = new DonneeDynamiqueValeur();
        valeur2.setIdDonneeDynamiqueValeur(10L);

        assertThat(valeur1).isEqualTo(valeur2);
        assertThat(valeur2).isEqualTo(valeur1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        DonneeDynamiqueValeur valeur1 = new DonneeDynamiqueValeur();
        valeur1.setIdDonneeDynamiqueValeur(10L);
        DonneeDynamiqueValeur valeur2 = new DonneeDynamiqueValeur();
        valeur2.setIdDonneeDynamiqueValeur(20L);

        assertThat(valeur1).isNotEqualTo(valeur2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        DonneeDynamiqueValeur valeur1 = new DonneeDynamiqueValeur();
        DonneeDynamiqueValeur valeur2 = new DonneeDynamiqueValeur();
        valeur2.setIdDonneeDynamiqueValeur(5L);

        assertThat(valeur1.equals(valeur2)).isFalse();
        assertThat(valeur1.equals(new DonneeDynamiqueValeur())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        DonneeDynamiqueValeur valeur1 = new DonneeDynamiqueValeur();
        valeur1.setIdDonneeDynamiqueValeur(1L);
        DonneeDynamiqueValeur valeur2 = new DonneeDynamiqueValeur();
        valeur2.setIdDonneeDynamiqueValeur(2L);

        assertThat(valeur1.hashCode()).isEqualTo(valeur2.hashCode());
        assertThat(valeur1.hashCode()).isEqualTo(DonneeDynamiqueValeur.class.hashCode());
    }
}
