package univ.gov.campusfaso.dgri_accreditation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import univ.gov.campusfaso.dgri_accreditation.enums.FileStorageScope;
import univ.gov.campusfaso.dgri_accreditation.service.FileManagerService;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "app.file-storage.base-dir=target/test-uploads",
        "app.file-storage.candidature-dir=target/test-uploads/candidatures",
        "app.file-storage.legacy-dir=target/test-legacy-uploads"
})
class FileManagerServiceTest {

    @Autowired
    private FileManagerService fileManagerService;

    @Test
    void storeLoadAndDeleteFile(@TempDir Path tempDir) {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cv.pdf",
                "application/pdf",
                "contenu-test".getBytes());

        var upload = fileManagerService.store(file, FileStorageScope.DOCUMENTS, "dossiers");

        assertTrue(upload.getStoredReference().startsWith("/accreditations/uploads/documents/"));
        assertTrue(upload.getStoredReference().contains("/dossiers/"));
        assertTrue(fileManagerService.exists(upload.getStoredReference()));
        assertEquals("cv.pdf", upload.getOriginalFilename());

        fileManagerService.delete(upload.getStoredReference());
        assertTrue(!fileManagerService.exists(upload.getStoredReference()));
    }
}
