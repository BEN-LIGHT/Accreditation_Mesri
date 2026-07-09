package univ.gov.campusfaso.accreditations_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dto.TypeEquipeDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeEquipeService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TYPE_EQUIPE)
public class TypeEquipeController {

    private final TypeEquipeService typeEquipeService;

    @GetMapping()
    public ResponseEntity<List<TypeEquipeDTO>> getAll(
            @RequestParam(required = false) Long idTypeEtablissement) {
        List<TypeEquipeDTO> resultat = idTypeEtablissement != null
                ? typeEquipeService.findByTypeEtablissement(idTypeEtablissement)
                : typeEquipeService.findAll();
        return ResponseEntity.ok(resultat);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TypeEquipeDTO> getById(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(typeEquipeService.findById(id));
    }

    @PostMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TypeEquipeDTO> create(@RequestBody TypeEquipeDTO createTypeEquipeDTO)
            throws ResourceNotFoundException, DtoNullException {
        return new ResponseEntity<>(typeEquipeService.create(createTypeEquipeDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TypeEquipeDTO> update(@PathVariable Long id,
                                                 @RequestBody TypeEquipeDTO updateTypeEquipeDTO)
            throws ResourceNotFoundException, DtoNullException {
        return ResponseEntity.ok(typeEquipeService.update(id, updateTypeEquipeDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws ResourceNotFoundException {
        typeEquipeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
