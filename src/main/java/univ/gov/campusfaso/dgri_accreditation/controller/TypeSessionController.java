package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeSessionDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeSessionService;

import java.util.List;

@Tag(name = "TypeSession", description = "Endpoints TypeSession")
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
    public ResponseEntity<TypeSessionDTO> create(@Valid @RequestBody TypeSessionDTO createTypeSessionDTO)
            throws ResourceNotFoundException, DtoNullException {
        return new ResponseEntity<>(typeSessionService.create(createTypeSessionDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TypeSessionDTO> update(@PathVariable Long id, @Valid @RequestBody TypeSessionDTO updateTypeSessionDTO)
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
