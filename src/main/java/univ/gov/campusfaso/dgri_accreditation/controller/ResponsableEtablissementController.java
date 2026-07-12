package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.ResponsableEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.ResponsableEtablissementService;

import java.util.List;

@Tag(name = "ResponsableEtablissement", description = "Endpoints ResponsableEtablissement")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.RESPONSABLE_ETABLISSEMENT)
@Slf4j
public class ResponsableEtablissementController {
	
	private final ResponsableEtablissementService responsableEtablissementService;
	
	
	@GetMapping()
	public ResponseEntity<List<ResponsableEtablissementDTO>> getAllResponsableEtablissement() {
		List<ResponsableEtablissementDTO> responsableEtablissementDTOS = responsableEtablissementService.findAll();
		return ResponseEntity.ok(responsableEtablissementDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ResponsableEtablissementDTO> getResponsableEtablissementById(@PathVariable Long id) throws ResourceNotFoundException {
		ResponsableEtablissementDTO responsableEtablissementDTO = responsableEtablissementService.findById(id);
		return ResponseEntity.ok(responsableEtablissementDTO);
	}
	
	@PostMapping()
	public ResponseEntity<ResponsableEtablissementDTO> createResponsableEtablissement(@Valid @RequestBody ResponsableEtablissementDTO createTesponsableEtablissementDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		ResponsableEtablissementDTO responsableEtablissementDTO = responsableEtablissementService.create(createTesponsableEtablissementDTO);
		return new ResponseEntity<>(responsableEtablissementDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<ResponsableEtablissementDTO> updateResponsableEtablissement(@PathVariable Long id, @Valid @RequestBody ResponsableEtablissementDTO updateResponsableEtablissementDTO) throws ResourceNotFoundException, DtoNullException, FileNotSupportedException {
		ResponsableEtablissementDTO responsableEtablissementDTO = responsableEtablissementService.update(id, updateResponsableEtablissementDTO);
		return ResponseEntity.ok(responsableEtablissementDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteResponsableEtablissement(@PathVariable Long id) throws ResourceNotFoundException {
		responsableEtablissementService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
