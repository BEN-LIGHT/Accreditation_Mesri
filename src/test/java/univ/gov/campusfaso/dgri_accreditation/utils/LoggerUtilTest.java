package univ.gov.campusfaso.dgri_accreditation.utils;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.assertj.core.api.Assertions.assertThat;

class LoggerUtilTest {

    @Test
    void getLogger_returnsLoggerNamedAfterClass() {
        Logger logger = LoggerUtil.getLogger(LoggerUtilTest.class);

        assertThat(logger).isNotNull();
        assertThat(logger.getName()).isEqualTo(LoggerUtilTest.class.getName());
    }

    @Test
    void constructor_isPrivate() throws NoSuchMethodException {
        Constructor<LoggerUtil> constructor = LoggerUtil.class.getDeclaredConstructor();

        assertThat(Modifier.isPrivate(constructor.getModifiers())).isTrue();
    }
}
