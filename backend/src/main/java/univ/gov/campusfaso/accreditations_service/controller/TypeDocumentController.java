package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dto.AnneeDTO;
import univ.gov.campusfaso.accreditations_service.dto.TypeDocumentDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.AnneeService;
import univ.gov.campusfaso.accreditations_service.service.TypeDocumentService;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_DOCUMENT)
@Slf4j
public class TypeDocumentController {
	
	private final TypeDocumentService typeDocumentService;
	
	
	@GetMapping()
	public ResponseEntity<List<TypeDocumentDTO>> getAllTypeDocument() {
		List<TypeDocumentDTO> typeDocumentDTOS = typeDocumentService.findAll();
		return ResponseEntity.ok(typeDocumentDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<TypeDocumentDTO> getTypeDocumentById(@PathVariable Long id) throws ResourceNotFoundException {
		TypeDocumentDTO typeDocument = typeDocumentService.findById(id);
		return ResponseEntity.ok(typeDocument);
	}
	
	@PostMapping()
	public ResponseEntity<TypeDocumentDTO> createTypeDocument(@RequestBody TypeDocumentDTO createTypeDocumentDTO) throws DtoNullException {
		TypeDocumentDTO typeDocumentDTO = typeDocumentService.create(createTypeDocumentDTO);
		return new ResponseEntity<>(typeDocumentDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TypeDocumentDTO> updateTypeDocument(@PathVariable Long id, @RequestBody TypeDocumentDTO updateTypeDocumentDTO) throws ResourceNotFoundException, DtoNullException {
		TypeDocumentDTO typeDocumentDTO = typeDocumentService.update(id, updateTypeDocumentDTO);
		return ResponseEntity.ok(typeDocumentDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTypeDocument(@PathVariable Long id) throws ResourceNotFoundException {
		typeDocumentService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
