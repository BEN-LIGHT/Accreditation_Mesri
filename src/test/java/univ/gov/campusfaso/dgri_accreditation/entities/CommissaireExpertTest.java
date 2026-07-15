package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CommissaireExpertTest {

    @Test
    void prePersist_setsCreatedAndLastModifiedDateToToday() {
        CommissaireExpert commissaire = new CommissaireExpert();

        commissaire.prePersist();

        assertThat(commissaire.getCreatedDate()).isEqualTo(LocalDate.now());
        assertThat(commissaire.getLastModifiedDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void preUpdate_updatesOnlyLastModifiedDate() {
        CommissaireExpert commissaire = new CommissaireExpert();
        LocalDate ancienneDateCreation = LocalDate.now().minusYears(1);
        commissaire.setCreatedDate(ancienneDateCreation);
        commissaire.setLastModifiedDate(ancienneDateCreation);

        commissaire.preUpdate();

        assertThat(commissaire.getCreatedDate()).isEqualTo(ancienneDateCreation);
        assertThat(commissaire.getLastModifiedDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void defaultActif_isTrue() {
        CommissaireExpert commissaire = new CommissaireExpert();

        assertThat(commissaire.getActif()).isTrue();
    }

    @Test
    void gettersAndSetters_roundTrip() {
        CommissaireExpert commissaire = new CommissaireExpert();

        commissaire.setId(1L);
        commissaire.setSpecialite("Informatique");
        commissaire.setDiplomes("PhD Informatique");
        commissaire.setExperienceAnnees(5);
        commissaire.setActif(false);

        assertThat(commissaire.getId()).isEqualTo(1L);
        assertThat(commissaire.getSpecialite()).isEqualTo("Informatique");
        assertThat(commissaire.getDiplomes()).isEqualTo("PhD Informatique");
        assertThat(commissaire.getExperienceAnnees()).isEqualTo(5);
        assertThat(commissaire.getActif()).isFalse();
    }
}
