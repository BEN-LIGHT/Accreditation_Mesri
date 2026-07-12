package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeNotification;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeNotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeDocumentService;
import univ.gov.campusfaso.dgri_accreditation.service.TypeNotificationService;

import java.util.List;

@Tag(name = "TypeNotification", description = "Endpoints TypeNotification")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_NOTIFICATION)
@Slf4j
public class TypeNotificationController {
	
	private final TypeNotificationService typeNotificationService;
	
	
	@GetMapping()
	public ResponseEntity<List<TypeNotificationDTO>> getAllTypeNotifications() {
		List<TypeNotificationDTO> typeNotificationDTOS = typeNotificationService.findAll();
		return ResponseEntity.ok(typeNotificationDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<TypeNotificationDTO> getTypeNotificationById(@PathVariable Long id) throws ResourceNotFoundException {
		TypeNotificationDTO typeNotification = typeNotificationService.findById(id);
		return ResponseEntity.ok(typeNotification);
	}
	
	@PostMapping()
	public ResponseEntity<TypeNotificationDTO> createNotification(@Valid @RequestBody TypeNotificationDTO createTypeNotificationDTO) throws ResourceNotFoundException, DtoNullException {
		TypeNotificationDTO typeNotificationDTO = typeNotificationService.create(createTypeNotificationDTO);
		return new ResponseEntity<>(typeNotificationDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TypeNotificationDTO> updateTypeNotification(@PathVariable Long id, @Valid @RequestBody TypeNotificationDTO updateTypeNotificationDTO) throws ResourceNotFoundException, DtoNullException {
		TypeNotificationDTO typeNotificationDTO = typeNotificationService.update(id, updateTypeNotificationDTO);
		return ResponseEntity.ok(typeNotificationDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTypeNotification(@PathVariable Long id) throws ResourceNotFoundException {
		typeNotificationService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
