package univ.gov.campusfaso.dgri_accreditation.exceptions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DtoNullExceptionTest {

    @Test
    void constructor_setsMessage() {
        DtoNullException exception = new DtoNullException("Le DTO ne doit pas etre null");

        assertThat(exception.getMessage()).isEqualTo("Le DTO ne doit pas etre null");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    void thrownException_isCatchableAsRuntimeException() {
        assertThatThrownBy(() -> {
            throw new DtoNullException("DTO manquant");
        })
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DTO manquant");
    }
}
