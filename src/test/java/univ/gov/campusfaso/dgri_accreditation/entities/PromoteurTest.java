package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PromoteurTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(1L);

        assertThat(promoteur.equals(promoteur)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(1L);

        assertThat(promoteur.equals(null)).isFalse();
        assertThat(promoteur.equals("not a Promoteur")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Promoteur promoteur1 = new Promoteur();
        promoteur1.setIdPromoteur(10L);
        Promoteur promoteur2 = new Promoteur();
        promoteur2.setIdPromoteur(10L);

        assertThat(promoteur1).isEqualTo(promoteur2);
        assertThat(promoteur2).isEqualTo(promoteur1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Promoteur promoteur1 = new Promoteur();
        promoteur1.setIdPromoteur(10L);
        Promoteur promoteur2 = new Promoteur();
        promoteur2.setIdPromoteur(20L);

        assertThat(promoteur1).isNotEqualTo(promoteur2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Promoteur promoteur1 = new Promoteur();
        Promoteur promoteur2 = new Promoteur();
        promoteur2.setIdPromoteur(5L);

        assertThat(promoteur1.equals(promoteur2)).isFalse();
        assertThat(promoteur1.equals(new Promoteur())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Promoteur promoteur1 = new Promoteur();
        promoteur1.setIdPromoteur(1L);
        Promoteur promoteur2 = new Promoteur();
        promoteur2.setIdPromoteur(2L);

        assertThat(promoteur1.hashCode()).isEqualTo(promoteur2.hashCode());
        assertThat(promoteur1.hashCode()).isEqualTo(Promoteur.class.hashCode());
    }
}
