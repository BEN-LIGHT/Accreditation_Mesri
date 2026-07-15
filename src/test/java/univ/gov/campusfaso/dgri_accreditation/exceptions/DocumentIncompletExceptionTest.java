package univ.gov.campusfaso.dgri_accreditation.exceptions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentIncompletExceptionTest {

    @Test
    void constructor_setsMessage() {
        DocumentIncompletException exception = new DocumentIncompletException("Document incomplet");

        assertThat(exception.getMessage()).isEqualTo("Document incomplet");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    void thrownException_isCatchableAsRuntimeException() {
        assertThatThrownBy(() -> {
            throw new DocumentIncompletException("Pieces manquantes");
        })
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Pieces manquantes");
    }
}
