package univ.gov.campusfaso.dgri_accreditation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.config.ApiEndpoints;
import univ.gov.campusfaso.dgri_accreditation.dto.response.FileUploadResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.enums.FileStorageScope;
import univ.gov.campusfaso.dgri_accreditation.security.Roles;
import univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole;
import univ.gov.campusfaso.dgri_accreditation.service.FileManagerService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping(ApiEndpoints.FILES)
@RequiredArgsConstructor
@Tag(name = "Fichiers", description = "Upload, téléchargement et suppression de fichiers")
public class FileManagerController {

    private final FileManagerService fileManagerService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRole({ Roles.ADMIN, Roles.AGENT, Roles.CANDIDAT })
    @Operation(summary = "Uploader un fichier",
            description = "Types acceptés : JPEG, PNG, GIF, WEBP, PDF. Taille max : 10 Mo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fichier uploadé avec succès"),
            @ApiResponse(responseCode = "400", description = "Fichier invalide"),
            @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<FileUploadResponseDTO> upload(
            @Parameter(description = "Fichier à uploader") @RequestParam("file") MultipartFile file,
            @Parameter(description = "Périmètre de stockage") @RequestParam(defaultValue = "DOCUMENTS") FileStorageScope scope,
            @Parameter(description = "Sous-répertoire (ex. dossiers, cv)") @RequestParam(required = false) String subdirectory) {
        return ResponseEntity.ok(fileManagerService.store(file, scope, subdirectory));
    }

    @GetMapping("/download")
    @RequireRole({ Roles.ADMIN, Roles.AGENT, Roles.CANDIDAT })
    @Operation(summary = "Télécharger un fichier", description = "Télécharge un fichier via sa référence stockée.")
    public ResponseEntity<Resource> download(
            @Parameter(description = "Référence stockée (ex. /accreditations/uploads/documents/general/uuid.pdf)")
            @RequestParam("storedReference") String storedReference) throws IOException {
        Resource resource = fileManagerService.loadAsResource(storedReference);
        Path filePath = fileManagerService.resolvePhysicalPath(storedReference);

        String contentType = Files.probeContentType(filePath);
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        String filename = filePath.getFileName().toString();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    @GetMapping("/preview")
    @RequireRole({ Roles.ADMIN, Roles.AGENT, Roles.CANDIDAT })
    @Operation(summary = "Prévisualiser un fichier", description = "Renvoie le fichier pour affichage inline dans le navigateur.")
    public ResponseEntity<Resource> preview(
            @Parameter(description = "Référence stockée") @RequestParam("storedReference") String storedReference)
            throws IOException {
        Resource resource = fileManagerService.loadAsResource(storedReference);
        Path filePath = fileManagerService.resolvePhysicalPath(storedReference);

        String contentType = Files.probeContentType(filePath);
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        String filename = filePath.getFileName().toString();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }

    @DeleteMapping
    @RequireRole({ Roles.ADMIN, Roles.AGENT })
    @Operation(summary = "Supprimer un fichier")
    public ResponseEntity<Map<String, String>> delete(
            @Parameter(description = "Référence stockée") @RequestParam("storedReference") String storedReference) {
        fileManagerService.delete(storedReference);
        return ResponseEntity.ok(Map.of("message", "Fichier supprimé avec succès"));
    }
}
