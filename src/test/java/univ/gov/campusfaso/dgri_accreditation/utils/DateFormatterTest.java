package univ.gov.campusfaso.dgri_accreditation.utils;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;

class DateFormatterTest {

    private final DateFormatter dateFormatter = new DateFormatter();

    @Test
    void getInstantDateString_nullDate_returnsNull() {
        assertThat(dateFormatter.getInstantDateString(null)).isNull();
    }

    @Test
    void getInstantDateString_validDate_returnsFormattedString() {
        Instant instant = Instant.parse("2026-03-15T10:00:00Z");

        String result = dateFormatter.getInstantDateString(instant);

        String expected = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.systemDefault())
                .format(instant);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void getLocalDateString_nullDate_returnsNull() {
        assertThat(dateFormatter.getLocalDateString(null)).isNull();
    }

    @Test
    void getLocalDateString_validDate_returnsFormattedString() {
        LocalDate date = LocalDate.of(2026, 3, 15);

        String result = dateFormatter.getLocalDateString(date);

        assertThat(result).isEqualTo("15/03/2026");
    }
}
