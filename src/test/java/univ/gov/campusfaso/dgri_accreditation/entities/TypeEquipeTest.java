package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TypeEquipeTest {

    @Test
    void equals_sameReference_returnsTrue() {
        TypeEquipe typeEquipe = new TypeEquipe();
        typeEquipe.setIdTypeEquipe(1L);

        assertThat(typeEquipe.equals(typeEquipe)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        TypeEquipe typeEquipe = new TypeEquipe();
        typeEquipe.setIdTypeEquipe(1L);

        assertThat(typeEquipe.equals(null)).isFalse();
        assertThat(typeEquipe.equals("not a TypeEquipe")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        TypeEquipe typeEquipe1 = new TypeEquipe();
        typeEquipe1.setIdTypeEquipe(10L);
        TypeEquipe typeEquipe2 = new TypeEquipe();
        typeEquipe2.setIdTypeEquipe(10L);

        assertThat(typeEquipe1).isEqualTo(typeEquipe2);
        assertThat(typeEquipe2).isEqualTo(typeEquipe1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        TypeEquipe typeEquipe1 = new TypeEquipe();
        typeEquipe1.setIdTypeEquipe(10L);
        TypeEquipe typeEquipe2 = new TypeEquipe();
        typeEquipe2.setIdTypeEquipe(20L);

        assertThat(typeEquipe1).isNotEqualTo(typeEquipe2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        TypeEquipe typeEquipe1 = new TypeEquipe();
        TypeEquipe typeEquipe2 = new TypeEquipe();
        typeEquipe2.setIdTypeEquipe(5L);

        assertThat(typeEquipe1.equals(typeEquipe2)).isFalse();
        assertThat(typeEquipe1.equals(new TypeEquipe())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        TypeEquipe typeEquipe1 = new TypeEquipe();
        typeEquipe1.setIdTypeEquipe(1L);
        TypeEquipe typeEquipe2 = new TypeEquipe();
        typeEquipe2.setIdTypeEquipe(2L);

        assertThat(typeEquipe1.hashCode()).isEqualTo(typeEquipe2.hashCode());
        assertThat(typeEquipe1.hashCode()).isEqualTo(TypeEquipe.class.hashCode());
    }
}
