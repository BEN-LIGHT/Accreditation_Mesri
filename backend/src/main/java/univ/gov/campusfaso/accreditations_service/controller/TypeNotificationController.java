package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeNotification;
import univ.gov.campusfaso.accreditations_service.dto.TypeDocumentDTO;
import univ.gov.campusfaso.accreditations_service.dto.TypeNotificationDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeDocumentService;
import univ.gov.campusfaso.accreditations_service.service.TypeNotificationService;

import java.util.List;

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
	public ResponseEntity<TypeNotificationDTO> createNotification(@RequestBody TypeNotificationDTO createTypeNotificationDTO) throws ResourceNotFoundException, DtoNullException {
		TypeNotificationDTO typeNotificationDTO = typeNotificationService.create(createTypeNotificationDTO);
		return new ResponseEntity<>(typeNotificationDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TypeNotificationDTO> updateTypeNotification(@PathVariable Long id, @RequestBody TypeNotificationDTO updateTypeNotificationDTO) throws ResourceNotFoundException, DtoNullException {
		TypeNotificationDTO typeNotificationDTO = typeNotificationService.update(id, updateTypeNotificationDTO);
		return ResponseEntity.ok(typeNotificationDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteTypeNotification(@PathVariable Long id) throws ResourceNotFoundException {
		typeNotificationService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
