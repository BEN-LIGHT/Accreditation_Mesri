package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnneeTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Annee annee = new Annee();
        annee.setIdAnnee(1L);

        assertThat(annee.equals(annee)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Annee annee = new Annee();
        annee.setIdAnnee(1L);

        assertThat(annee.equals(null)).isFalse();
        assertThat(annee.equals("not an Annee")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Annee annee1 = new Annee();
        annee1.setIdAnnee(10L);
        Annee annee2 = new Annee();
        annee2.setIdAnnee(10L);

        assertThat(annee1).isEqualTo(annee2);
        assertThat(annee2).isEqualTo(annee1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Annee annee1 = new Annee();
        annee1.setIdAnnee(10L);
        Annee annee2 = new Annee();
        annee2.setIdAnnee(20L);

        assertThat(annee1).isNotEqualTo(annee2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Annee annee1 = new Annee();
        Annee annee2 = new Annee();
        annee2.setIdAnnee(5L);

        assertThat(annee1.equals(annee2)).isFalse();
        assertThat(annee1.equals(new Annee())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Annee annee1 = new Annee();
        annee1.setIdAnnee(1L);
        Annee annee2 = new Annee();
        annee2.setIdAnnee(2L);

        assertThat(annee1.hashCode()).isEqualTo(annee2.hashCode());
        assertThat(annee1.hashCode()).isEqualTo(Annee.class.hashCode());
    }
}
