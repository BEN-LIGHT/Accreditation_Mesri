package univ.gov.campusfaso.dgri_accreditation.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.dto.response.FileUploadResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.enums.FileStorageScope;

import java.nio.file.Path;

public interface FileManagerService {

    FileUploadResponseDTO store(MultipartFile file, FileStorageScope scope, String subdirectory);

    Resource loadAsResource(String storedReference);

    Path resolvePhysicalPath(String storedReference);

    void delete(String storedReference);

    boolean exists(String storedReference);

    String toPublicUrl(String storedReference);
}
