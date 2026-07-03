package univ.gov.campusfaso.dgri_accreditation.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.file-storage")
public class FileStorageProperties {

    public static final String PUBLIC_PATH_PREFIX = "/accreditations/uploads/";

    private String baseDir = "accreditations/uploads";

    private String candidatureDir = "accreditations/uploads/candidatures";

    private String legacyDir = "uploads";

    private String publicBaseUrl = "";

    private long maxFileSizeBytes = 10 * 1024 * 1024;
}
