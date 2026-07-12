package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.EquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.EquipeService;

import java.util.List;

@Tag(name = "Equipe", description = "Endpoints Equipe")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.EQUIPE)
public class EquipeController {

    private final EquipeService equipeService;

    @GetMapping()
    public ResponseEntity<List<EquipeDTO>> getAll(
            @RequestParam(required = false) Long idPromoteur) {
        List<EquipeDTO> resultat = idPromoteur != null
                ? equipeService.findByPromoteur(idPromoteur)
                : equipeService.findAll();
        return ResponseEntity.ok(resultat);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipeDTO> getById(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(equipeService.findById(id));
    }

    @PostMapping()
    public ResponseEntity<EquipeDTO> create(@Valid @RequestBody EquipeDTO createEquipeDTO)
            throws ResourceNotFoundException, DtoNullException {
        return new ResponseEntity<>(equipeService.create(createEquipeDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipeDTO> update(@PathVariable Long id, @Valid @RequestBody EquipeDTO updateEquipeDTO)
            throws ResourceNotFoundException, DtoNullException {
        return ResponseEntity.ok(equipeService.update(id, updateEquipeDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) throws ResourceNotFoundException {
        equipeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
