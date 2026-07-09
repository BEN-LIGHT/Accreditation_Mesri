package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dao.entity.SessionAccreditation;
import univ.gov.campusfaso.accreditations_service.dto.SessionAccreditationDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.SessionAccreditationService;


import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.SESSION_ACCREDIDATION)
@Slf4j
public class SessionController {
	private final SessionAccreditationService sessionAccreditationService;
	
	@GetMapping()
	public ResponseEntity<List<SessionAccreditationDTO>> getAllSessions() {
		List<SessionAccreditationDTO> sessionAccreditationDTOS = sessionAccreditationService.findAll();
		return ResponseEntity.ok(sessionAccreditationDTOS);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<SessionAccreditationDTO> getSessionById(@PathVariable Long id) throws ResourceNotFoundException {
		SessionAccreditationDTO sessionAccreditationDTO = sessionAccreditationService.findById(id);
		return ResponseEntity.ok(sessionAccreditationDTO);
	}
	
	@PostMapping()
	public ResponseEntity<SessionAccreditationDTO> createSessionAccreditation(@RequestBody SessionAccreditationDTO createSessionAccreditationDTO) throws ResourceNotFoundException, DtoNullException {
		SessionAccreditationDTO sessionAccreditationDTO = sessionAccreditationService.create(createSessionAccreditationDTO);
		return new ResponseEntity<>(sessionAccreditationDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<SessionAccreditationDTO> updateSessionAccreditation(@PathVariable Long id, @RequestBody SessionAccreditationDTO updateSessionAccreditationDTO) throws ResourceNotFoundException, DtoNullException {
		SessionAccreditationDTO sessionAccreditationDTO = sessionAccreditationService.update(id, updateSessionAccreditationDTO);
		return ResponseEntity.ok(sessionAccreditationDTO);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteSessionAccreditation(@PathVariable Long id) throws ResourceNotFoundException {
		sessionAccreditationService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
