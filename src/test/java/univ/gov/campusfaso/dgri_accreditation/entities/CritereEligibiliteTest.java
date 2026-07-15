package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CritereEligibiliteTest {

    @Test
    void equals_sameReference_returnsTrue() {
        CritereEligibilite critere = new CritereEligibilite();
        critere.setIdCritereEligibilite(1L);

        assertThat(critere.equals(critere)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        CritereEligibilite critere = new CritereEligibilite();
        critere.setIdCritereEligibilite(1L);

        assertThat(critere.equals(null)).isFalse();
        assertThat(critere.equals("not a CritereEligibilite")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        CritereEligibilite critere1 = new CritereEligibilite();
        critere1.setIdCritereEligibilite(10L);
        CritereEligibilite critere2 = new CritereEligibilite();
        critere2.setIdCritereEligibilite(10L);

        assertThat(critere1).isEqualTo(critere2);
        assertThat(critere2).isEqualTo(critere1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        CritereEligibilite critere1 = new CritereEligibilite();
        critere1.setIdCritereEligibilite(10L);
        CritereEligibilite critere2 = new CritereEligibilite();
        critere2.setIdCritereEligibilite(20L);

        assertThat(critere1).isNotEqualTo(critere2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        CritereEligibilite critere1 = new CritereEligibilite();
        CritereEligibilite critere2 = new CritereEligibilite();
        critere2.setIdCritereEligibilite(5L);

        assertThat(critere1.equals(critere2)).isFalse();
        assertThat(critere1.equals(new CritereEligibilite())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        CritereEligibilite critere1 = new CritereEligibilite();
        critere1.setIdCritereEligibilite(1L);
        CritereEligibilite critere2 = new CritereEligibilite();
        critere2.setIdCritereEligibilite(2L);

        assertThat(critere1.hashCode()).isEqualTo(critere2.hashCode());
        assertThat(critere1.hashCode()).isEqualTo(CritereEligibilite.class.hashCode());
    }
}
