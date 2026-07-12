package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.EtablissementService;

import java.util.List;

@Tag(name = "Etablissement", description = "Endpoints Etablissement")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.ETABLISSEMENT)
@Slf4j
public class EtablissementController {
	
	private final EtablissementService etablissementService;
	
	
	@GetMapping()
	public ResponseEntity<List<EtablissementDTO>> getAllEtablissement() {
		List<EtablissementDTO> etablissementDTOS = etablissementService.findAll();
		return ResponseEntity.ok(etablissementDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<EtablissementDTO> getEtablissementById(@PathVariable Long id) throws ResourceNotFoundException, DtoNullException {
		EtablissementDTO etablissement = etablissementService.findById(id);
		return ResponseEntity.ok(etablissement);
	}
	
	@PostMapping()
	public ResponseEntity<EtablissementDTO> createEtablissement(@Valid @RequestBody EtablissementDTO createEtablissementDTO) throws ResourceNotFoundException, DtoNullException {
		EtablissementDTO etablissementDTO = etablissementService.create(createEtablissementDTO);
		return new ResponseEntity<>(etablissementDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<EtablissementDTO> updateEtablissement(@PathVariable Long id, @Valid @RequestBody EtablissementDTO updateEtablissementDTO) throws ResourceNotFoundException, DtoNullException {
		EtablissementDTO etablissementDTO = etablissementService.update(id, updateEtablissementDTO);
		return ResponseEntity.ok(etablissementDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteEtablissement(@PathVariable Long id) throws ResourceNotFoundException {
		etablissementService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
