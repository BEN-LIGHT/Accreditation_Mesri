package univ.gov.campusfaso.dgri_accreditation.utils;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FileExtensionTest {

    private final FileExtension fileExtension = new FileExtension();

    @Test
    void getFileExtension_noDot_returnsEmptyString() {
        assertThat(fileExtension.getFileExtension("archive")).isEmpty();
    }

    @Test
    void getFileExtension_dotAtEnd_returnsEmptyString() {
        assertThat(fileExtension.getFileExtension("archive.")).isEmpty();
    }

    @Test
    void getFileExtension_normalFilename_returnsLowercaseExtension() {
        assertThat(fileExtension.getFileExtension("dossier.ZIP")).isEqualTo("zip");
    }

    @Test
    void getFileExtension_multipleDots_returnsLastExtension() {
        assertThat(fileExtension.getFileExtension("archive.tar.gz")).isEqualTo("gz");
    }
}
