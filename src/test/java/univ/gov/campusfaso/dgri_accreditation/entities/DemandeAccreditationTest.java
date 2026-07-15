package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DemandeAccreditationTest {

    @Test
    void equals_sameReference_returnsTrue() {
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(1L);

        assertThat(demande.equals(demande)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(1L);

        assertThat(demande.equals(null)).isFalse();
        assertThat(demande.equals("not a DemandeAccreditation")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        DemandeAccreditation demande1 = new DemandeAccreditation();
        demande1.setIdDemandeAccreditation(10L);
        DemandeAccreditation demande2 = new DemandeAccreditation();
        demande2.setIdDemandeAccreditation(10L);

        assertThat(demande1).isEqualTo(demande2);
        assertThat(demande2).isEqualTo(demande1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        DemandeAccreditation demande1 = new DemandeAccreditation();
        demande1.setIdDemandeAccreditation(10L);
        DemandeAccreditation demande2 = new DemandeAccreditation();
        demande2.setIdDemandeAccreditation(20L);

        assertThat(demande1).isNotEqualTo(demande2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        DemandeAccreditation demande1 = new DemandeAccreditation();
        DemandeAccreditation demande2 = new DemandeAccreditation();
        demande2.setIdDemandeAccreditation(5L);

        assertThat(demande1.equals(demande2)).isFalse();
        assertThat(demande1.equals(new DemandeAccreditation())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        DemandeAccreditation demande1 = new DemandeAccreditation();
        demande1.setIdDemandeAccreditation(1L);
        DemandeAccreditation demande2 = new DemandeAccreditation();
        demande2.setIdDemandeAccreditation(2L);

        assertThat(demande1.hashCode()).isEqualTo(demande2.hashCode());
        assertThat(demande1.hashCode()).isEqualTo(DemandeAccreditation.class.hashCode());
    }
}
