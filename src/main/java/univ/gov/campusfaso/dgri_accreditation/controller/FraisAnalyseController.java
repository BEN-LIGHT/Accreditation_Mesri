package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.FraisAnalyse;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.FraisAnalyseRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CRUD des tarifs de frais d'analyse (cahier UC05).
 * Utilisé par l'écran d'administration : liste, création, suppression.
 */
@Tag(name = "FraisAnalyse", description = "Endpoints FraisAnalyse")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.FRAIS_ANALYSE)
public class FraisAnalyseController {

    private final FraisAnalyseRepository repository;
    private final TypeDemandeRepository typeDemandeRepository;

    @Autowired
    public FraisAnalyseController(FraisAnalyseRepository repository,
                                  TypeDemandeRepository typeDemandeRepository) {
        this.repository = repository;
        this.typeDemandeRepository = typeDemandeRepository;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> liste() {
        List<Map<String, Object>> result = repository.findAll().stream()
                .map(this::toReponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Création d'un tarif. Body JSON :
     *   {
     *     "montant": 50000,
     *     "dateEntreeVigueur": "2026-01-01",
     *     "idTypeDemande": 1
     *   }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> creer(@RequestBody Map<String, Object> body) {
        Object montantRaw = body.get("montant");
        Object idTypeRaw = body.get("idTypeDemande");
        if (montantRaw == null || idTypeRaw == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap(
                    "message", "Champs requis : montant, idTypeDemande"));
        }
        Long idType = ((Number) idTypeRaw).longValue();
        TypeDemande td = typeDemandeRepository.findById(idType).orElse(null);
        if (td == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap(
                    "message", "Type de demande introuvable : " + idType));
        }

        FraisAnalyse f = new FraisAnalyse();
        f.setMontant(new BigDecimal(montantRaw.toString()));
        Object dev = body.get("dateEntreeVigueur");
        f.setDateEntreeVigueur(dev != null ? LocalDate.parse(dev.toString()) : LocalDate.now());
        f.setTypeDemande(td);
        f.setOrigineDiplome((String) body.get("origineDiplome"));

        FraisAnalyse enregistre = repository.save(f);
        return ResponseEntity.status(HttpStatus.CREATED).body(toReponse(enregistre));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toReponse(FraisAnalyse f) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idFraisAnalyse", f.getIdFraisAnalyse());
        m.put("montant", f.getMontant());
        m.put("dateEntreeVigueur", f.getDateEntreeVigueur());
        m.put("origineDiplome", f.getOrigineDiplome());
        if (f.getTypeDemande() != null) {
            m.put("idTypeDemande", f.getTypeDemande().getIdTypeDemande());
            m.put("libelleTypeDemande", f.getTypeDemande().getLibelleTypeDemande());
        }
        return m;
    }
}
