package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EquipeTest {

    @Test
    void equals_sameReference_returnsTrue() {
        Equipe equipe = new Equipe();
        equipe.setIdEquipe(1L);

        assertThat(equipe.equals(equipe)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        Equipe equipe = new Equipe();
        equipe.setIdEquipe(1L);

        assertThat(equipe.equals(null)).isFalse();
        assertThat(equipe.equals("not an Equipe")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        Equipe equipe1 = new Equipe();
        equipe1.setIdEquipe(10L);
        Equipe equipe2 = new Equipe();
        equipe2.setIdEquipe(10L);

        assertThat(equipe1).isEqualTo(equipe2);
        assertThat(equipe2).isEqualTo(equipe1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        Equipe equipe1 = new Equipe();
        equipe1.setIdEquipe(10L);
        Equipe equipe2 = new Equipe();
        equipe2.setIdEquipe(20L);

        assertThat(equipe1).isNotEqualTo(equipe2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Equipe equipe1 = new Equipe();
        Equipe equipe2 = new Equipe();
        equipe2.setIdEquipe(5L);

        assertThat(equipe1.equals(equipe2)).isFalse();
        assertThat(equipe1.equals(new Equipe())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        Equipe equipe1 = new Equipe();
        equipe1.setIdEquipe(1L);
        Equipe equipe2 = new Equipe();
        equipe2.setIdEquipe(2L);

        assertThat(equipe1.hashCode()).isEqualTo(equipe2.hashCode());
        assertThat(equipe1.hashCode()).isEqualTo(Equipe.class.hashCode());
    }
}
