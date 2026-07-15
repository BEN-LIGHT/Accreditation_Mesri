package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResponsableEtablissementTest {

    @Test
    void equals_sameReference_returnsTrue() {
        ResponsableEtablissement responsable = new ResponsableEtablissement();
        responsable.setIdResponsableEtablissement(1L);

        assertThat(responsable.equals(responsable)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        ResponsableEtablissement responsable = new ResponsableEtablissement();
        responsable.setIdResponsableEtablissement(1L);

        assertThat(responsable.equals(null)).isFalse();
        assertThat(responsable.equals("not a ResponsableEtablissement")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        ResponsableEtablissement responsable1 = new ResponsableEtablissement();
        responsable1.setIdResponsableEtablissement(10L);
        ResponsableEtablissement responsable2 = new ResponsableEtablissement();
        responsable2.setIdResponsableEtablissement(10L);

        assertThat(responsable1).isEqualTo(responsable2);
        assertThat(responsable2).isEqualTo(responsable1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        ResponsableEtablissement responsable1 = new ResponsableEtablissement();
        responsable1.setIdResponsableEtablissement(10L);
        ResponsableEtablissement responsable2 = new ResponsableEtablissement();
        responsable2.setIdResponsableEtablissement(20L);

        assertThat(responsable1).isNotEqualTo(responsable2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        ResponsableEtablissement responsable1 = new ResponsableEtablissement();
        ResponsableEtablissement responsable2 = new ResponsableEtablissement();
        responsable2.setIdResponsableEtablissement(5L);

        assertThat(responsable1.equals(responsable2)).isFalse();
        assertThat(responsable1.equals(new ResponsableEtablissement())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        ResponsableEtablissement responsable1 = new ResponsableEtablissement();
        responsable1.setIdResponsableEtablissement(1L);
        ResponsableEtablissement responsable2 = new ResponsableEtablissement();
        responsable2.setIdResponsableEtablissement(2L);

        assertThat(responsable1.hashCode()).isEqualTo(responsable2.hashCode());
        assertThat(responsable1.hashCode()).isEqualTo(ResponsableEtablissement.class.hashCode());
    }
}
