package univ.gov.campusfaso.accreditations_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.accreditations_service.config.EndpointConfig;
import univ.gov.campusfaso.accreditations_service.dao.entity.CritereEligibilite;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeDemande;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.ENiveauCritere;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.ETypeCritere;
import univ.gov.campusfaso.accreditations_service.dao.repository.CritereEligibiliteRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeDemandeRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CRUD des critères d'éligibilité (cahier §6.3.1).
 *
 * Utilisé par l'écran d'administration : liste, création, suppression.
 * Les critères sont rattachés à un type de demande et portent un niveau
 * d'exigence (OBLIGATOIRE / RECOMMANDE / INFORMATIF).
 */
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.CRITERES_ELIGIBILITE)
public class CritereEligibiliteController {

    private final CritereEligibiliteRepository repository;
    private final TypeDemandeRepository typeDemandeRepository;

    @Autowired
    public CritereEligibiliteController(CritereEligibiliteRepository repository,
                                        TypeDemandeRepository typeDemandeRepository) {
        this.repository = repository;
        this.typeDemandeRepository = typeDemandeRepository;
    }

    /** Liste tous les critères (actifs ou non) — utilisé par l'admin. */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> liste() {
        List<Map<String, Object>> result = repository.findAll().stream()
                .map(this::toReponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Création d'un critère. Body JSON attendu :
     *   {
     *     "libelle": "...",                  // obligatoire
     *     "categorie": "PIECE",              // optionnel
     *     "niveau": "OBLIGATOIRE",           // obligatoire (enum)
     *     "dateEntreeVigueur": "2026-01-01", // ISO yyyy-MM-dd, optionnel (par défaut today)
     *     "idTypeDemande": 1,                // obligatoire
     *     "actif": true                      // optionnel (par défaut true)
     *   }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> creer(@RequestBody Map<String, Object> body) {
        String libelle = (String) body.get("libelle");
        Object idTypeRaw = body.get("idTypeDemande");
        String niveau = (String) body.get("niveau");
        if (libelle == null || libelle.trim().isEmpty() || idTypeRaw == null || niveau == null) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("message",
                            "Champs requis : libelle, idTypeDemande, niveau"));
        }
        Long idType = ((Number) idTypeRaw).longValue();
        TypeDemande td = typeDemandeRepository.findById(idType).orElse(null);
        if (td == null) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("message",
                            "Type de demande introuvable : " + idType));
        }

        CritereEligibilite c = new CritereEligibilite();
        c.setLibelle(libelle);
        c.setCategorie((String) body.getOrDefault("categorie", null));
        c.setNiveau(ENiveauCritere.valueOf(niveau));
        Object dev = body.get("dateEntreeVigueur");
        c.setDateEntreeVigueur(dev != null ? LocalDate.parse(dev.toString()) : LocalDate.now());
        c.setActif(body.get("actif") == null || Boolean.TRUE.equals(body.get("actif")));
        c.setTypeDemande(td);
        Object typeCritereRaw = body.get("typeCritere");
        if (typeCritereRaw != null) {
            c.setTypeCritere(ETypeCritere.valueOf(typeCritereRaw.toString()));
        }

        CritereEligibilite enregistre = repository.save(c);
        return ResponseEntity.status(HttpStatus.CREATED).body(toReponse(enregistre));
    }

    /** Suppression d'un critère. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Mapping vers une réponse JSON-safe (pas d'entité brute pour éviter les
     * problèmes de relations LAZY pendant la sérialisation Jackson).
     */
    private Map<String, Object> toReponse(CritereEligibilite c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idCritereEligibilite", c.getIdCritereEligibilite());
        m.put("libelle", c.getLibelle());
        m.put("categorie", c.getCategorie());
        m.put("niveau", c.getNiveau());
        m.put("typeCritere", c.getTypeCritere());
        m.put("dateEntreeVigueur", c.getDateEntreeVigueur());
        m.put("actif", c.isActif());
        if (c.getTypeDemande() != null) {
            m.put("idTypeDemande", c.getTypeDemande().getIdTypeDemande());
            m.put("libelleTypeDemande", c.getTypeDemande().getLibelleTypeDemande());
        }
        return m;
    }
}
