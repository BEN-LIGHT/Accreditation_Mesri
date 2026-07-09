package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dto.EtablissementDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.EtablissementService;

import java.util.List;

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
	public ResponseEntity<EtablissementDTO> createEtablissement(@RequestBody EtablissementDTO createEtablissementDTO) throws ResourceNotFoundException, DtoNullException {
		EtablissementDTO etablissementDTO = etablissementService.create(createEtablissementDTO);
		return new ResponseEntity<>(etablissementDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<EtablissementDTO> updateEtablissement(@PathVariable Long id, @RequestBody EtablissementDTO updateEtablissementDTO) throws ResourceNotFoundException, DtoNullException {
		EtablissementDTO etablissementDTO = etablissementService.update(id, updateEtablissementDTO);
		return ResponseEntity.ok(etablissementDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteEtablissement(@PathVariable Long id) throws ResourceNotFoundException {
		etablissementService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
