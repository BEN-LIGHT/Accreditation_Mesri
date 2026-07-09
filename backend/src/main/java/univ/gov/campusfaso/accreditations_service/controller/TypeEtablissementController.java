package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeEtablissementService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_ETABLISSEMENT)
@Slf4j
public class TypeEtablissementController {
	
	private final TypeEtablissementService typeEtablissementService;
	
	
	@GetMapping()
	public ResponseEntity<List<TypeEtablissementDTO>> getAllTypeEtablissement() {
		List<TypeEtablissementDTO> typeEtablissementDTOS = typeEtablissementService.findAll();
		return ResponseEntity.ok(typeEtablissementDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<TypeEtablissementDTO> getTypeEtablissementById(@PathVariable Long id) throws ResourceNotFoundException {
		TypeEtablissementDTO typeEtablissement = typeEtablissementService.findById(id);
		return ResponseEntity.ok(typeEtablissement);
	}
	
	@PostMapping()
	public ResponseEntity<TypeEtablissementDTO> createTypeEtablissement(@RequestBody TypeEtablissementDTO createTypeEtablissementDTO) throws ResourceNotFoundException, DtoNullException {
		TypeEtablissementDTO typeEtablissementDTO = typeEtablissementService.create(createTypeEtablissementDTO);
		return new ResponseEntity<>(typeEtablissementDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TypeEtablissementDTO> updateTypeEtablissement(@PathVariable Long id, @RequestBody TypeEtablissementDTO updateTypeEtablissementDTO) throws ResourceNotFoundException, DtoNullException {
		TypeEtablissementDTO typeEtablissementDTO = typeEtablissementService.update(id, updateTypeEtablissementDTO);
		return ResponseEntity.ok(typeEtablissementDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTypeRecherche(@PathVariable Long id) throws ResourceNotFoundException {
		typeEtablissementService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
