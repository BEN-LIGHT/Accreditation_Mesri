package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeDemandeService;

import java.util.List;

@Tag(name = "TypeDemande", description = "Endpoints TypeDemande")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_DEMANDE)
@Slf4j
public class TypeDemandeController {
	
	private final TypeDemandeService typeDemandeService;
	
	@GetMapping()
	public ResponseEntity<List<TypeDemandeDTO>> getAllTypeDemande() {
		List<TypeDemandeDTO> typeDemandeDTOS = typeDemandeService.findAll();
		return ResponseEntity.ok(typeDemandeDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<TypeDemandeDTO> getTypeDemandeById(@PathVariable Long id) throws ResourceNotFoundException {
		TypeDemandeDTO typeDemandeDTO = typeDemandeService.findById(id);
		return ResponseEntity.ok(typeDemandeDTO);
	}
	
	@PostMapping()
	public ResponseEntity<TypeDemandeDTO> createTypeDemande(@Valid @RequestBody TypeDemandeDTO createTypeDemandeDTO) throws ResourceNotFoundException, DtoNullException {
		TypeDemandeDTO typeDemandeDTO = typeDemandeService.create(createTypeDemandeDTO);
		return new ResponseEntity<>(typeDemandeDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TypeDemandeDTO> updateTypeDemande(@PathVariable Long id, @Valid @RequestBody TypeDemandeDTO updateTypeDemandeDTO) throws ResourceNotFoundException, DtoNullException {
		TypeDemandeDTO typeDemandeDTO = typeDemandeService.update(id, updateTypeDemandeDTO);
		return ResponseEntity.ok(typeDemandeDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTypeDemande(@PathVariable Long id) throws ResourceNotFoundException {
		typeDemandeService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
