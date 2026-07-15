package univ.gov.campusfaso.dgri_accreditation.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import univ.gov.campusfaso.dgri_accreditation.config.FileStorageConfig;
import univ.gov.campusfaso.dgri_accreditation.config.FileStorageProperties;
import univ.gov.campusfaso.dgri_accreditation.dto.response.FileUploadResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.enums.FileStorageScope;
import univ.gov.campusfaso.dgri_accreditation.exceptions.BadRequestException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.FileManagerService;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileManagerServiceImpl implements FileManagerService {

    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/gif",
            "image/webp",
            "application/pdf"
    );

    private final FileStorageConfig fileStorageConfig;
    private final FileStorageProperties properties;

    @PostConstruct
    void assertUploadDirectoriesWritable() {
        for (Path directory : List.of(
                fileStorageConfig.resolvedBaseDir(),
                fileStorageConfig.resolvedCandidatureDir(),
                fileStorageConfig.resolvedLegacyDir())) {
            try {
                Files.createDirectories(directory);
                Path probe = directory.resolve(".write-probe-" + UUID.randomUUID());
                Files.write(probe, new byte[] {0});
                Files.deleteIfExists(probe);
            } catch (IOException e) {
                throw new IllegalStateException(
                        "Le répertoire d'upload n'est pas accessible en écriture : " + directory, e);
            }
        }
    }

    @Override
    public FileUploadResponseDTO store(MultipartFile file, FileStorageScope scope, String subdirectory) {
        validateUpload(file);

        String safeSubdirectory = sanitizeSubdirectory(subdirectory);
        Path storageRoot = storageRoot(scope);
        Path uploadDirectory = storageRoot.resolve(safeSubdirectory).normalize();

        if (!uploadDirectory.startsWith(storageRoot)) {
            throw new BadRequestException("Sous-répertoire invalide.");
        }

        try {
            Files.createDirectories(uploadDirectory);

            String extension = extractExtension(file.getOriginalFilename());
            String storedKey = safeSubdirectory + "/" + UUID.randomUUID() + extension;
            Path target = storageRoot.resolve(storedKey).normalize();

            if (!target.startsWith(storageRoot)) {
                throw new BadRequestException("Chemin de stockage invalide.");
            }

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String storedReference = buildStoredReference(scope, storedKey);

            log.info("Fichier enregistré : {} -> {}", storedReference, target);

            return FileUploadResponseDTO.builder()
                    .storedReference(storedReference)
                    .originalFilename(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .url(toPublicUrl(storedReference))
                    .build();
        } catch (IOException e) {
            log.error("Erreur lors de l'enregistrement du fichier : {}", e.getMessage(), e);
            throw new BadRequestException("Erreur lors de l'enregistrement du fichier : " + e.getMessage());
        }
    }

    @Override
    public Resource loadAsResource(String storedReference) {
        Path path = resolvePhysicalPath(storedReference);
        try {
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Fichier introuvable ou illisible : " + storedReference);
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new BadRequestException("Référence fichier invalide : " + storedReference);
        }
    }

    @Override
    public Path resolvePhysicalPath(String storedReference) {
        if (storedReference == null || storedReference.isBlank()) {
            throw new BadRequestException("Référence fichier vide.");
        }

        String relativeKey = extractRelativeKey(storedReference);
        FileStorageScope scope = resolveScope(relativeKey);
        Path storageRoot = storageRoot(scope);
        Path candidate = storageRoot.resolve(stripScopePrefix(relativeKey, scope)).normalize();

        if (!candidate.startsWith(storageRoot)) {
            throw new BadRequestException("Chemin fichier invalide : " + storedReference);
        }
        if (Files.exists(candidate)) {
            return candidate;
        }

        Path legacyCandidate = fileStorageConfig.resolvedLegacyDir()
                .resolve(Path.of(relativeKey).getFileName())
                .normalize();
        if (Files.exists(legacyCandidate)) {
            log.warn("Fichier résolu via le dossier legacy uploads/ : {}", legacyCandidate);
            return legacyCandidate;
        }

        return candidate;
    }

    @Override
    public void delete(String storedReference) {
        if (storedReference == null || storedReference.isBlank()) {
            return;
        }

        Path file = resolvePhysicalPath(storedReference);
        try {
            if (Files.exists(file)) {
                Files.delete(file);
                log.info("Fichier supprimé : {}", storedReference);
            }
        } catch (IOException e) {
            log.error("Erreur lors de la suppression du fichier {} : {}", storedReference, e.getMessage(), e);
            throw new BadRequestException("Erreur lors de la suppression du fichier : " + e.getMessage());
        }
    }

    @Override
    public boolean exists(String storedReference) {
        if (storedReference == null || storedReference.isBlank()) {
            return false;
        }
        try {
            return Files.exists(resolvePhysicalPath(storedReference));
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Override
    public String toPublicUrl(String storedReference) {
        if (storedReference == null || storedReference.isBlank()) {
            return storedReference;
        }

        String relative = storedReference.trim();
        if (relative.startsWith("http://") || relative.startsWith("https://")) {
            return relative;
        }
        if (!relative.startsWith(properties.getPublicPathPrefix())) {
            relative = properties.getPublicPathPrefix() + extractRelativeKey(storedReference);
        }

        String publicBaseUrl = properties.getPublicBaseUrl();
        if (publicBaseUrl != null && !publicBaseUrl.isBlank()) {
            return stripTrailingSlashes(publicBaseUrl) + relative;
        }

        try {
            return ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path(relative)
                    .build()
                    .toUriString();
        } catch (IllegalStateException e) {
            return relative;
        }
    }

    private void validateUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException(
                    "Type de fichier non autorisé. Types acceptés : JPEG, PNG, GIF, WEBP, PDF.");
        }

        if (file.getSize() > properties.getMaxFileSizeBytes()) {
            throw new BadRequestException(
                    "Le fichier est trop volumineux. Taille maximale : "
                            + (properties.getMaxFileSizeBytes() / (1024 * 1024)) + " Mo.");
        }
    }

    private Path storageRoot(FileStorageScope scope) {
        if (scope == FileStorageScope.CANDIDATURE) {
            return fileStorageConfig.resolvedCandidatureDir();
        }
        return fileStorageConfig.resolvedBaseDir().resolve(scope.segment());
    }

    private String buildStoredReference(FileStorageScope scope, String storedKey) {
        return properties.getPublicPathPrefix() + scope.segment() + "/" + storedKey;
    }

    private String stripScopePrefix(String relativeKey, FileStorageScope scope) {
        String prefix = scope.segment() + "/";
        if (relativeKey.startsWith(prefix)) {
            return relativeKey.substring(prefix.length());
        }
        if (relativeKey.equals(scope.segment())) {
            return "";
        }
        return relativeKey;
    }

    private FileStorageScope resolveScope(String relativeKey) {
        String firstSegment = relativeKey.contains("/")
                ? relativeKey.substring(0, relativeKey.indexOf('/'))
                : relativeKey;

        for (FileStorageScope scope : FileStorageScope.values()) {
            if (scope.segment().equals(firstSegment)) {
                return scope;
            }
        }
        return FileStorageScope.DOCUMENTS;
    }

    private String extractRelativeKey(String storedReference) {
        String ref = storedReference.trim().replace("\\", "/");

        if (ref.contains("://")) {
            int prefixIndex = ref.indexOf(properties.getPublicPathPrefix());
            if (prefixIndex >= 0) {
                ref = ref.substring(prefixIndex + properties.getPublicPathPrefix().length());
            } else {
                ref = ref.substring(ref.lastIndexOf('/') + 1);
            }
        }

        if (ref.startsWith(properties.getPublicPathPrefix())) {
            ref = ref.substring(properties.getPublicPathPrefix().length());
        }
        while (ref.startsWith("/")) {
            ref = ref.substring(1);
        }
        if (ref.contains("..")) {
            throw new BadRequestException("Chemin fichier invalide : " + storedReference);
        }
        return ref;
    }

    private String sanitizeSubdirectory(String subdirectory) {
        if (subdirectory == null || subdirectory.isBlank()) {
            return "general";
        }
        String normalized = stripTrailingSlashes(stripLeadingSlashes(
                subdirectory.trim().replace("\\", "/")));
        String sanitized = normalized
                .replaceAll("[^a-zA-Z0-9/_-]", "_")
                .toLowerCase(Locale.ROOT);
        if (sanitized.contains("..") || sanitized.isBlank()) {
            throw new BadRequestException("Sous-répertoire invalide.");
        }
        return sanitized;
    }

    /**
     * Retire les '/' de tête sans expression régulière (évite S5852 : un
     * quantificateur {@code +} dans une regex est signalé comme risque de
     * backtracking exponentiel/ReDoS, même quand il est en réalité linéaire).
     */
    private static String stripLeadingSlashes(String value) {
        int start = 0;
        while (start < value.length() && value.charAt(start) == '/') {
            start++;
        }
        return value.substring(start);
    }

    /** Retire les '/' de fin sans expression régulière (voir {@link #stripLeadingSlashes}). */
    private static String stripTrailingSlashes(String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        return value.substring(0, end);
    }

    private String extractExtension(String originalFilename) {
        String cleaned = StringUtils.cleanPath(originalFilename != null ? originalFilename : "");
        if (cleaned.contains(".")) {
            return cleaned.substring(cleaned.lastIndexOf('.'));
        }
        return "";
    }
}
