package univ.gov.campusfaso.dgri_accreditation.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ERoleTest {

    @Test
    void values_containsAllFourRoles() {
        assertThat(ERole.values())
                .containsExactly(ERole.ADMIN, ERole.AGENT_INSTRUCTEUR, ERole.PROMOTEUR, ERole.COMMISSAIRE_EXPERT);
    }

    @Test
    void valueOf_resolvesEachConstantByName() {
        assertThat(ERole.valueOf("ADMIN")).isEqualTo(ERole.ADMIN);
        assertThat(ERole.valueOf("AGENT_INSTRUCTEUR")).isEqualTo(ERole.AGENT_INSTRUCTEUR);
        assertThat(ERole.valueOf("PROMOTEUR")).isEqualTo(ERole.PROMOTEUR);
        assertThat(ERole.valueOf("COMMISSAIRE_EXPERT")).isEqualTo(ERole.COMMISSAIRE_EXPERT);
    }

    @Test
    void valueOf_unknownName_throwsIllegalArgumentException() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> ERole.valueOf("INCONNU"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
