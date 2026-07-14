package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.Arrete;
import univ.gov.campusfaso.dgri_accreditation.repositories.ArreteRepository;
import univ.gov.campusfaso.dgri_accreditation.service.ArreteService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Téléchargement du PDF d'arrêté, vérification publique et renouvellement.
 */
@Tag(name = "Arrete", description = "Endpoints Arrete")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.ARRETES)
public class ArreteController {

    private static final String CLE_DATE_SIGNATURE = "dateSignature";
    private static final String CLE_DATE_EXPIRATION = "dateExpiration";

    private final ArreteRepository arreteRepository;
    private final ArreteService arreteService;

    @Autowired
    public ArreteController(ArreteRepository arreteRepository, ArreteService arreteService) {
        this.arreteRepository = arreteRepository;
        this.arreteService = arreteService;
    }

    /** Téléchargement du PDF par numéro. */
    @GetMapping("/{numero}/pdf")
    public ResponseEntity<byte[]> telechargerPdf(@PathVariable String numero) {
        return arreteRepository.findByNumeroArrete(numero)
                .map(this::lireFichier)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Vérification publique (QR Code). */
    @GetMapping("/verifier/{numero}")
    public ResponseEntity<Map<String, Object>> verifier(@PathVariable String numero) {
        return arreteRepository.findByNumeroArrete(numero)
                .map(this::resumePublic)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Renouvellement de l'accréditation pour 1 an.
     * Vérifie l'existence du numéro, génère un nouveau PDF, met à jour les dates.
     */
    @PostMapping("/{numero}/renouveler")
    public ResponseEntity<Map<String, Object>> renouveler(@PathVariable String numero) {
        try {
            Arrete arrete = arreteService.renouvelerAccreditation(numero);
            Map<String, Object> reponse = new LinkedHashMap<>();
            reponse.put("nouveauNumero", arrete.getNumeroArrete());
            reponse.put(CLE_DATE_SIGNATURE, arrete.getDateSignature());
            reponse.put(CLE_DATE_EXPIRATION, arrete.getDateExpiration());
            reponse.put("idDemande",
                    arrete.getDemandeAccreditation().getIdDemandeAccreditation());
            return ResponseEntity.ok(reponse);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /** Consultation d'un arrêté pour pré-remplissage du formulaire de renouvellement. */
    @GetMapping("/{numero}/info")
    public ResponseEntity<Map<String, Object>> info(@PathVariable String numero) {
        return arreteRepository.findByNumeroArrete(numero)
                .map(a -> {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("numero", a.getNumeroArrete());
                    r.put(CLE_DATE_SIGNATURE, a.getDateSignature());
                    r.put(CLE_DATE_EXPIRATION, a.getDateExpiration());
                    r.put("etablissement",
                            a.getDemandeAccreditation().getEtablissement().getNomEtablissement());
                    r.put("promoteur",
                            a.getDemandeAccreditation().getPromoteur().getNomPromoteur()
                            + " " + a.getDemandeAccreditation().getPromoteur().getPrenomPromoteur());
                    r.put("idDemande",
                            a.getDemandeAccreditation().getIdDemandeAccreditation());
                    return ResponseEntity.ok(r);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private ResponseEntity<byte[]> lireFichier(Arrete arrete) {
        try {
            Path chemin = Paths.get(arrete.getCheminPdf());
            if (!Files.exists(chemin)) return ResponseEntity.notFound().build();
            byte[] octets = Files.readAllBytes(chemin);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=arrete-" + arrete.getNumeroArrete() + ".pdf")
                    .body(octets);
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de lire le PDF", e);
        }
    }

    private Map<String, Object> resumePublic(Arrete a) {
        Map<String, Object> resume = new HashMap<>();
        resume.put("numero", a.getNumeroArrete());
        resume.put(CLE_DATE_SIGNATURE, a.getDateSignature());
        resume.put(CLE_DATE_EXPIRATION, a.getDateExpiration());
        resume.put("etablissement",
                a.getDemandeAccreditation().getEtablissement().getNomEtablissement());
        return resume;
    }
}
