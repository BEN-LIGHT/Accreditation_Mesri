package univ.gov.campusfaso.dgri_accreditation.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import univ.gov.campusfaso.dgri_accreditation.config.ApiEndpoints;

import java.util.Map;

@RestController
@RequestMapping(ApiEndpoints.HEALTH)
@Tag(name = "Health", description = "Santé de l'application")
public class HealthController {

    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "dgri-accreditation"
        ));
    }
}
