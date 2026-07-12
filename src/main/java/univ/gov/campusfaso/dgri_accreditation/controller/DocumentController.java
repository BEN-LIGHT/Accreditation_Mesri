package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.DocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.DocumentService;

import java.io.File;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Tag(name = "Document", description = "Endpoints Document")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.DOCUMENT)
@Slf4j
public class DocumentController {
	
	private final DocumentService documentService;

	@Value("${file.upload.base-dir:accreditations/uploads}")
	private String uploadDir;

	@GetMapping()
	public ResponseEntity<List<DocumentDTO>> getAllDocument() {
		List<DocumentDTO> documentDTOS = documentService.findAll();
		return ResponseEntity.ok(documentDTOS);
	}

	/**
	 * Renvoie le CONTENU binaire du document.
	 * Utilisé par l'agent DGRI pour ouvrir une pièce jointe dans son navigateur
	 * (PDF ou image) depuis la page d'instruction d'un dossier.
	 *
	 * "inline" dans Content-Disposition : le navigateur affiche le fichier au
	 * lieu de le télécharger automatiquement (plus pratique pour visualiser).
	 */
	@GetMapping("/{id}/contenu")
	public ResponseEntity<Resource> telechargerContenu(@PathVariable Long id) throws ResourceNotFoundException, DtoNullException {
		DocumentDTO doc = documentService.findById(id);
		if (doc == null || doc.getLienDocument() == null) {
			return ResponseEntity.notFound().build();
		}
		try {
			// Le lien peut être absolu (legacy) ou relatif à uploadDir.
			Path chemin = Paths.get(doc.getLienDocument());
			if (!chemin.isAbsolute()) {
				chemin = Paths.get(uploadDir).resolve(chemin);
			}
			Resource resource = new UrlResource(chemin.toUri());
			if (!resource.exists() || !resource.isReadable()) {
				return ResponseEntity.notFound().build();
			}

			String contentType = Files.probeContentType(chemin);
			MediaType mediaType = contentType != null
					? MediaType.parseMediaType(contentType)
					: MediaType.APPLICATION_OCTET_STREAM;

			return ResponseEntity.ok()
					.contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION,
							"inline; filename=\"" + (doc.getNomDocument() != null
									? doc.getNomDocument()
									: chemin.getFileName().toString()) + "\"")
					.body(resource);
		} catch (MalformedURLException e) {
			return ResponseEntity.notFound().build();
		} catch (java.io.IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	/**
	 * Liste les documents rattachés à une demande d'accréditation donnée.
	 * Évite à l'agent de tirer tous les documents puis filtrer côté client.
	 */
	@GetMapping("/demande/{idDemande}")
	public ResponseEntity<List<DocumentDTO>> getDocumentsParDemande(@PathVariable Long idDemande) {
		return ResponseEntity.ok(documentService.findByDemande(idDemande));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<DocumentDTO> getDocumentById(@PathVariable Long id) throws ResourceNotFoundException, DtoNullException {
		DocumentDTO documentDTO = documentService.findById(id);
		return ResponseEntity.ok(documentDTO);
	}
	
	@PostMapping()
	public ResponseEntity<DocumentDTO> createDocument(@RequestBody DocumentDTO createDocumentDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		DocumentDTO documentDTO = documentService.create(createDocumentDTO);
		return new ResponseEntity<>(documentDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<DocumentDTO> updateDocument(@PathVariable Long id, @RequestBody DocumentDTO updateDocumentDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		DocumentDTO documentDTO = documentService.update(id, updateDocumentDTO);
		return ResponseEntity.ok(documentDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteDocument(@PathVariable Long id) throws ResourceNotFoundException {
		documentService.delete(id);
		return ResponseEntity.noContent().build();
	}

	/** Valide une pièce justificative (agent instructeur ou admin). */
	@PostMapping("/{id}/valider")
	@PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
	public ResponseEntity<DocumentDTO> valider(@PathVariable Long id,
												@RequestParam(required = false) String commentaire) {
		return ResponseEntity.ok(documentService.valider(id, commentaire));
	}

	/** Rejette une pièce justificative avec motif obligatoire (agent instructeur ou admin). */
	@PostMapping("/{id}/rejeter")
	@PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
	public ResponseEntity<DocumentDTO> rejeter(@PathVariable Long id, @RequestParam String motif) {
		return ResponseEntity.ok(documentService.rejeter(id, motif));
	}
}
