package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dto.TypeNotificationDTO;
import univ.gov.campusfaso.accreditations_service.dto.TypeRechercheDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeNotificationService;
import univ.gov.campusfaso.accreditations_service.service.TypeRechercheService;

import java.util.List;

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
	public ResponseEntity<TypeRechercheDTO> createTypeRecherche(@RequestBody TypeRechercheDTO createTypeRecherche) throws ResourceNotFoundException, DtoNullException {
		TypeRechercheDTO typeRechercheDTO = typeRechercheService.create(createTypeRecherche);
		return new ResponseEntity<>(typeRechercheDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TypeRechercheDTO> updateTypeRecherche(@PathVariable Long id, @RequestBody TypeRechercheDTO updateTypeRechercheDTO) throws ResourceNotFoundException, DtoNullException {
		TypeRechercheDTO typeRechercheDTO = typeRechercheService.update(id, updateTypeRechercheDTO);
		return ResponseEntity.ok(typeRechercheDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTypeRecherche(@PathVariable Long id) throws ResourceNotFoundException {
		typeRechercheService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
