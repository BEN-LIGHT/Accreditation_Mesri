package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.TableauDeBordDTO;
import univ.gov.campusfaso.dgri_accreditation.service.TableauDeBordService;

/**
 * Expose la synthèse du tableau de bord.
 *
 * Accessible aux trois rôles ; le périmètre des chiffres (ses demandes vs
 * toute la file) est décidé côté service selon le rôle de l'appelant.
 * En mode dev (profil 'keycloak' inactif), @PreAuthorize est court-circuité.
 */
@Tag(name = "TableauDeBord", description = "Endpoints TableauDeBord")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.TABLEAU_DE_BORD)
public class TableauDeBordController {

    private final TableauDeBordService tableauDeBordService;

    public TableauDeBordController(TableauDeBordService tableauDeBordService) {
        this.tableauDeBordService = tableauDeBordService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<TableauDeBordDTO> obtenir() {
        return ResponseEntity.ok(tableauDeBordService.obtenirTableauDeBord());
    }
}
