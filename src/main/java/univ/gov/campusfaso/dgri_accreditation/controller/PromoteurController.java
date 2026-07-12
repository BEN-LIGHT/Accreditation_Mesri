package univ.gov.campusfaso.dgri_accreditation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.PromoteurService;

import java.util.List;

@Tag(name = "Promoteurs", description = "Gestion des promoteurs (personnes ou structures qui déposent une demande d'accréditation)")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.PROMOTEUR)
@Slf4j
public class PromoteurController {

	private final PromoteurService promoteurService;

	@Operation(summary = "Lister les promoteurs", description = "Renvoie la liste complète des promoteurs enregistrés.")
	@ApiResponse(responseCode = "200", description = "Liste renvoyée")
	@GetMapping()
	public ResponseEntity<List<PromoteurDTO>> getAllPromoteurs() {
		List<PromoteurDTO> promoteurDTOS = promoteurService.findAll();
		return ResponseEntity.ok(promoteurDTOS);
	}

	@Operation(summary = "Récupérer un promoteur", description = "Renvoie le promoteur identifié par son id.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Promoteur trouvé"),
			@ApiResponse(responseCode = "404", description = "Aucun promoteur pour cet id")
	})
	@GetMapping("/{id}")
	public ResponseEntity<PromoteurDTO> getPromoteurById(@PathVariable Long id) throws ResourceNotFoundException {
		PromoteurDTO promoteurDTO = promoteurService.findById(id);
		return ResponseEntity.ok(promoteurDTO);
	}

	@Operation(summary = "Créer un promoteur", description = "Enregistre un nouveau promoteur à partir des données fournies.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Promoteur créé"),
			@ApiResponse(responseCode = "400", description = "Données invalides ou fichier non supporté")
	})
	@PostMapping()
	public ResponseEntity<PromoteurDTO> createPromateur(@Valid @RequestBody PromoteurDTO createPromoteurDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		PromoteurDTO promoteurDTO = promoteurService.create(createPromoteurDTO);
		return new ResponseEntity<>(promoteurDTO, HttpStatus.CREATED);
	}

	@Operation(summary = "Mettre à jour un promoteur", description = "Met à jour le promoteur identifié par son id.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Promoteur mis à jour"),
			@ApiResponse(responseCode = "404", description = "Aucun promoteur pour cet id")
	})
	@PutMapping("/{id}")
	public ResponseEntity<PromoteurDTO> updatePromoteur(@PathVariable Long id, @Valid @RequestBody PromoteurDTO updatePromoteurDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		PromoteurDTO promoteurDTO = promoteurService.update(id, updatePromoteurDTO);
		return ResponseEntity.ok(promoteurDTO);
	}

	@Operation(summary = "Supprimer un promoteur", description = "Supprime le promoteur identifié par son id.")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Promoteur supprimé"),
			@ApiResponse(responseCode = "404", description = "Aucun promoteur pour cet id")
	})
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePromoteur(@PathVariable Long id) throws ResourceNotFoundException {
		promoteurService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
