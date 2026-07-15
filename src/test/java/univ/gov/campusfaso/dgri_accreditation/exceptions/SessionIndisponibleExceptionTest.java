package univ.gov.campusfaso.dgri_accreditation.exceptions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SessionIndisponibleExceptionTest {

    @Test
    void constructor_setsMessage() {
        SessionIndisponibleException exception =
                new SessionIndisponibleException("Aucune session ouverte");

        assertThat(exception.getMessage()).isEqualTo("Aucune session ouverte");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    void thrownException_isCatchableAsRuntimeException() {
        assertThatThrownBy(() -> {
            throw new SessionIndisponibleException("Session fermee");
        })
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Session fermee");
    }
}
