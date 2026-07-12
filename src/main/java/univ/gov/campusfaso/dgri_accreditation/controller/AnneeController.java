package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.AnneeService;

import java.util.List;

@Tag(name = "Annee", description = "Endpoints Annee")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.ANNEE)
@Slf4j
public class AnneeController {
	
	private final AnneeService anneeService;
	
	
	@GetMapping()
	public ResponseEntity<List<AnneeDTO>> getAllAnnees() {
		List<AnneeDTO> annees = anneeService.findAll();
		return ResponseEntity.ok(annees);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<AnneeDTO> getAnneeById(@PathVariable Long id) throws ResourceNotFoundException, DtoNullException {
		AnneeDTO annee = anneeService.findById(id);
		return ResponseEntity.ok(annee);
	}
	
	@PostMapping()
	public ResponseEntity<AnneeDTO> createAnnee(@RequestBody AnneeDTO createAnneeDTO) throws ResourceNotFoundException, DtoNullException {
		AnneeDTO createdAnnee = anneeService.create(createAnneeDTO);
		return new ResponseEntity<>(createdAnnee, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<AnneeDTO> updateAnnee(@PathVariable Long id, @RequestBody AnneeDTO updateAnneeDTO) throws ResourceNotFoundException, DtoNullException {
		AnneeDTO updatedAnnee = anneeService.update(id, updateAnneeDTO);
		return ResponseEntity.ok(updatedAnnee);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteAnnee(@PathVariable Long id) throws ResourceNotFoundException {
		anneeService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
