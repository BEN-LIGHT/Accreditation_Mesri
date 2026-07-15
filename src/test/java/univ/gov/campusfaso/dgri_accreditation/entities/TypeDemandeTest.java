package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TypeDemandeTest {

    @Test
    void equals_sameReference_returnsTrue() {
        TypeDemande typeDemande = new TypeDemande();
        typeDemande.setIdTypeDemande(1L);

        assertThat(typeDemande.equals(typeDemande)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        TypeDemande typeDemande = new TypeDemande();
        typeDemande.setIdTypeDemande(1L);

        assertThat(typeDemande.equals(null)).isFalse();
        assertThat(typeDemande.equals("not a TypeDemande")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        TypeDemande typeDemande1 = new TypeDemande();
        typeDemande1.setIdTypeDemande(10L);
        TypeDemande typeDemande2 = new TypeDemande();
        typeDemande2.setIdTypeDemande(10L);

        assertThat(typeDemande1).isEqualTo(typeDemande2);
        assertThat(typeDemande2).isEqualTo(typeDemande1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        TypeDemande typeDemande1 = new TypeDemande();
        typeDemande1.setIdTypeDemande(10L);
        TypeDemande typeDemande2 = new TypeDemande();
        typeDemande2.setIdTypeDemande(20L);

        assertThat(typeDemande1).isNotEqualTo(typeDemande2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        TypeDemande typeDemande1 = new TypeDemande();
        TypeDemande typeDemande2 = new TypeDemande();
        typeDemande2.setIdTypeDemande(5L);

        assertThat(typeDemande1.equals(typeDemande2)).isFalse();
        assertThat(typeDemande1.equals(new TypeDemande())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        TypeDemande typeDemande1 = new TypeDemande();
        typeDemande1.setIdTypeDemande(1L);
        TypeDemande typeDemande2 = new TypeDemande();
        typeDemande2.setIdTypeDemande(2L);

        assertThat(typeDemande1.hashCode()).isEqualTo(typeDemande2.hashCode());
        assertThat(typeDemande1.hashCode()).isEqualTo(TypeDemande.class.hashCode());
    }
}
