package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dto.TypeSessionDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeSessionService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_SESSION)
public class TypeSessionController {

    private final TypeSessionService typeSessionService;

    @GetMapping()
    public ResponseEntity<List<TypeSessionDTO>> getAll() {
        return ResponseEntity.ok(typeSessionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TypeSessionDTO> getById(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(typeSessionService.findById(id));
    }

    @PostMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TypeSessionDTO> create(@RequestBody TypeSessionDTO createTypeSessionDTO)
            throws ResourceNotFoundException, DtoNullException {
        return new ResponseEntity<>(typeSessionService.create(createTypeSessionDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TypeSessionDTO> update(@PathVariable Long id, @RequestBody TypeSessionDTO updateTypeSessionDTO)
            throws ResourceNotFoundException, DtoNullException {
        return ResponseEntity.ok(typeSessionService.update(id, updateTypeSessionDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws ResourceNotFoundException {
        typeSessionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
