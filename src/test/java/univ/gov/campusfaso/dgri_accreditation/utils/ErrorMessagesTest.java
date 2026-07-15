package univ.gov.campusfaso.dgri_accreditation.utils;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ErrorMessagesTest {

    @Test
    void getFileNotSupportedMessage_formatsFileTypeAndFilename() {
        String message = ErrorMessages.getFileNotSupportedMessage("exe", "virus.exe");

        assertThat(message).isEqualTo("Type de fichier non supporté: type .virus.exe, exe");
    }

    @Test
    void getResourceNotFoundMessage_formatsResourceAndId() {
        String message = ErrorMessages.getResourceNotFoundMessage("Promoteur", 42L);

        assertThat(message).isEqualTo("Promoteur non trouvé avec l'ID: 42");
    }

    @Test
    void getDtoNullMessage_returnsFixedMessage() {
        String message = ErrorMessages.getDtoNullMessage();

        assertThat(message).isEqualTo("L'object ne doit pas pas être null");
    }

    @Test
    void constructor_isPrivateAndThrowsUnsupportedOperationException() throws NoSuchMethodException {
        Constructor<ErrorMessages> constructor = ErrorMessages.class.getDeclaredConstructor();
        assertThat(constructor.canAccess(null)).isFalse();
        constructor.setAccessible(true);

        assertThatThrownBy(constructor::newInstance)
                .isInstanceOf(InvocationTargetException.class)
                .cause()
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Cette classe ne peut pas être instanciée");
    }
}
