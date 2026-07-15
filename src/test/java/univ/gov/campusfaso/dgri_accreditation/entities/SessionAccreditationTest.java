package univ.gov.campusfaso.dgri_accreditation.entities;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SessionAccreditationTest {

    @Test
    void equals_sameReference_returnsTrue() {
        SessionAccreditation session = new SessionAccreditation();
        session.setIdSession(1L);

        assertThat(session.equals(session)).isTrue();
    }

    @Test
    void equals_nullOrDifferentType_returnsFalse() {
        SessionAccreditation session = new SessionAccreditation();
        session.setIdSession(1L);

        assertThat(session.equals(null)).isFalse();
        assertThat(session.equals("not a SessionAccreditation")).isFalse();
    }

    @Test
    void equals_sameNonNullId_returnsTrue() {
        SessionAccreditation session1 = new SessionAccreditation();
        session1.setIdSession(10L);
        SessionAccreditation session2 = new SessionAccreditation();
        session2.setIdSession(10L);

        assertThat(session1).isEqualTo(session2);
        assertThat(session2).isEqualTo(session1);
    }

    @Test
    void equals_differentId_returnsFalse() {
        SessionAccreditation session1 = new SessionAccreditation();
        session1.setIdSession(10L);
        SessionAccreditation session2 = new SessionAccreditation();
        session2.setIdSession(20L);

        assertThat(session1).isNotEqualTo(session2);
    }

    @Test
    void equals_nullId_returnsFalse() {
        SessionAccreditation session1 = new SessionAccreditation();
        SessionAccreditation session2 = new SessionAccreditation();
        session2.setIdSession(5L);

        assertThat(session1.equals(session2)).isFalse();
        assertThat(session1.equals(new SessionAccreditation())).isFalse();
    }

    @Test
    void hashCode_isStableAndClassBased() {
        SessionAccreditation session1 = new SessionAccreditation();
        session1.setIdSession(1L);
        SessionAccreditation session2 = new SessionAccreditation();
        session2.setIdSession(2L);

        assertThat(session1.hashCode()).isEqualTo(session2.hashCode());
        assertThat(session1.hashCode()).isEqualTo(SessionAccreditation.class.hashCode());
    }
}
