package univ.gov.campusfaso.dgri_accreditation.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FileUploadResponseDTO {

    String storedReference;
    String originalFilename;
    String contentType;
    long size;
    String url;
}
