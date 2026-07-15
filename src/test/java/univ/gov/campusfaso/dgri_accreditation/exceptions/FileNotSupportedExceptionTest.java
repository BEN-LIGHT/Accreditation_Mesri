package univ.gov.campusfaso.dgri_accreditation.exceptions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileNotSupportedExceptionTest {

    @Test
    void constructor_setsMessage() {
        FileNotSupportedException exception = new FileNotSupportedException("Type de fichier non supporte");

        assertThat(exception.getMessage()).isEqualTo("Type de fichier non supporte");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    void thrownException_isCatchableAsRuntimeException() {
        assertThatThrownBy(() -> {
            throw new FileNotSupportedException("Extension .exe refusee");
        })
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Extension .exe refusee");
    }
}
