package univ.gov.campusfaso.dgri_accreditation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

import univ.gov.campusfaso.dgri_accreditation.config.FileStorageProperties;
import univ.gov.campusfaso.dgri_accreditation.config.SmsProperties;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
@EnableRetry
@EnableConfigurationProperties({ SmsProperties.class, FileStorageProperties.class })
public class DgriAccreditationApplication {

    public static void main(String[] args) {
        loadEnvFiles();
        SpringApplication.run(DgriAccreditationApplication.class, args);
    }

    private static void loadEnvFiles() {
        Path projectRoot = Paths.get(System.getProperty("user.dir"));
        for (String name : new String[] { ".env", ".env.local" }) {
            Path file = projectRoot.resolve(name);
            if (!Files.isRegularFile(file)) {
                continue;
            }
            try {
                io.github.cdimascio.dotenv.Dotenv dotenv = io.github.cdimascio.dotenv.Dotenv.configure()
                        .filename(name)
                        .directory(projectRoot.toString())
                        .ignoreIfMissing()
                        .load();
                for (io.github.cdimascio.dotenv.DotenvEntry entry : dotenv.entries()) {
                    String key = entry.getKey();
                    if (System.getProperty(key) == null) {
                        System.setProperty(key, entry.getValue());
                    }
                }
            } catch (Exception ignored) {
                // Fichier absent ou illisible : on garde les défauts application.yml
            }
        }
    }
}
