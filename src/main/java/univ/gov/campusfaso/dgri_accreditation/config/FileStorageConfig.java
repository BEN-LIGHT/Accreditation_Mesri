package univ.gov.campusfaso.dgri_accreditation.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Stockage et exposition HTTP des fichiers sous {@code /accreditations/uploads/**}
 * et {@code /uploads/**} (legacy).
 */
@Configuration
@RequiredArgsConstructor
public class FileStorageConfig implements WebMvcConfigurer {

    private final FileStorageProperties properties;

    public static Path resolveUploadPath(String path) {
        File file = new File(path);
        if (file.isAbsolute()) {
            return file.toPath().toAbsolutePath().normalize();
        }
        return new File(System.getProperty("user.dir"), path).toPath().toAbsolutePath().normalize();
    }

    public Path resolvedBaseDir() {
        return resolveUploadPath(properties.getBaseDir());
    }

    public Path resolvedCandidatureDir() {
        return resolveUploadPath(properties.getCandidatureDir());
    }

    public Path resolvedLegacyDir() {
        return resolveUploadPath(properties.getLegacyDir());
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registerHandler(registry, FileStorageProperties.PUBLIC_PATH_PREFIX, resolvedBaseDir());
        registerHandler(registry, "/uploads/**", resolvedLegacyDir());
    }

    private void registerHandler(ResourceHandlerRegistry registry, String urlPattern, Path directory) {
        try {
            Files.createDirectories(directory);
            registry.addResourceHandler(urlPattern)
                    .addResourceLocations("file:" + directory + "/")
                    .setCachePeriod(3600);
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de configurer le répertoire de stockage : " + directory, e);
        }
    }
}
