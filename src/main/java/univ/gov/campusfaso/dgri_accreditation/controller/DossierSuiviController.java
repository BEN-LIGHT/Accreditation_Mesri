package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.DossierSuiviDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.DossierSuiviService;

import java.io.File;
import java.util.List;

@Tag(name = "DossierSuivi", description = "Endpoints DossierSuivi")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.DOSSIER_SUIVI)
@Slf4j
public class DossierSuiviController {
	private final DossierSuiviService dossierSuiviService;
	
	@GetMapping()
	public ResponseEntity<List<DossierSuiviDTO>> getAllDossierSuivis() {
		List<DossierSuiviDTO> dossierSuiviDTOS = dossierSuiviService.findAll();
		return ResponseEntity.ok(dossierSuiviDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<DossierSuiviDTO> getDossierSuiviById(@PathVariable Long id) throws ResourceNotFoundException, DtoNullException {
		DossierSuiviDTO dossierSuiviDTO = dossierSuiviService.findById(id);
		return ResponseEntity.ok(dossierSuiviDTO);
	}
	
	@PostMapping()
	public ResponseEntity<DossierSuiviDTO> createDossierSuivi(@RequestBody DossierSuiviDTO createDossierSuiviDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		DossierSuiviDTO dossierSuiviDTO = dossierSuiviService.create(createDossierSuiviDTO);
		return new ResponseEntity<>(dossierSuiviDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<DossierSuiviDTO> updateDossierSuivi(@PathVariable Long id, @RequestBody DossierSuiviDTO updateDossierSuiviDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		DossierSuiviDTO dossierSuiviDTO = dossierSuiviService.update(id, updateDossierSuiviDTO);
		return ResponseEntity.ok(dossierSuiviDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteDossierSuivi(@PathVariable Long id) throws ResourceNotFoundException {
		dossierSuiviService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
