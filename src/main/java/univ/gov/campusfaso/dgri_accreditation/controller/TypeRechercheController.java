package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeNotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeRechercheDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeNotificationService;
import univ.gov.campusfaso.dgri_accreditation.service.TypeRechercheService;

import java.util.List;

@Tag(name = "TypeRecherche", description = "Endpoints TypeRecherche")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_RECHERCHE)
@Slf4j
public class TypeRechercheController {
	
	private final TypeRechercheService typeRechercheService;
	
	
	@GetMapping()
	public ResponseEntity<List<TypeRechercheDTO>> getAllTypeRecherche() {
		List<TypeRechercheDTO> typeRechercheDTOS = typeRechercheService.findAll();
		return ResponseEntity.ok(typeRechercheDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<TypeRechercheDTO> getTypeRechercheById(@PathVariable Long id) throws ResourceNotFoundException {
		TypeRechercheDTO typeRecherche = typeRechercheService.findById(id);
		return ResponseEntity.ok(typeRecherche);
	}
	
	@PostMapping()
	public ResponseEntity<TypeRechercheDTO> createTypeRecherche(@Valid @RequestBody TypeRechercheDTO createTypeRecherche) throws ResourceNotFoundException, DtoNullException {
		TypeRechercheDTO typeRechercheDTO = typeRechercheService.create(createTypeRecherche);
		return new ResponseEntity<>(typeRechercheDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TypeRechercheDTO> updateTypeRecherche(@PathVariable Long id, @Valid @RequestBody TypeRechercheDTO updateTypeRechercheDTO) throws ResourceNotFoundException, DtoNullException {
		TypeRechercheDTO typeRechercheDTO = typeRechercheService.update(id, updateTypeRechercheDTO);
		return ResponseEntity.ok(typeRechercheDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTypeRecherche(@PathVariable Long id) throws ResourceNotFoundException {
		typeRechercheService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
