package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.service.RepertoireService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Répertoire public des établissements accrédités (§6.4).
 * Consultable sans authentification ; export CSV / Excel disponibles.
 */
@Tag(name = "Repertoire", description = "Endpoints Repertoire")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.REPERTOIRE)
public class RepertoireController {

    private final RepertoireService repertoireService;

    @Autowired
    public RepertoireController(RepertoireService repertoireService) {
        this.repertoireService = repertoireService;
    }

    /**
     * @Transactional(readOnly = true) : maintient la session Hibernate ouverte
     * pendant tout le mapping. Sans ça, le toReponse() qui lit les champs de
     * l'entité (et potentiellement ses relations LAZY) plante avec une
     * LazyInitializationException → 500.
     *
     * On NE retourne PAS List<Etablissement> brut : Jackson tenterait de
     * sérialiser promoteur / typeEtablissement / typeRecherche (relations
     * LAZY) → même erreur, JSON tronqué. On extrait uniquement les champs
     * scalaires utiles au frontend Répertoire.
     */
    @GetMapping
    @Transactional(readOnly = true)
    public List<Map<String, Object>> lister(@RequestParam(required = false) String region) {
        List<Etablissement> source = (region != null && !region.isEmpty())
                ? repertoireService.listerAccreditesParRegion(region)
                : repertoireService.listerAccredites();
        return source.stream().map(this::toReponse).collect(Collectors.toList());
    }

    /** Vue JSON-safe d'un établissement pour le répertoire public. */
    private Map<String, Object> toReponse(Etablissement e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idEtablissement", e.getIdEtablissement());
        m.put("nomEtablissement", e.getNomEtablissement());
        m.put("sigle", e.getSigle());
        m.put("region", e.getRegion());
        m.put("province", e.getProvince());
        m.put("commune", e.getCommune());
        m.put("emailEtablissement", e.getEmailEtablissement());
        m.put("siteWeb", e.getSiteWeb());
        m.put("adresseEtablissement", e.getAdresseEtablissement());
        m.put("telephoneEtablissement", e.getTelephoneEtablissement());
        return m;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportCsv() {
        byte[] csv = repertoireService.exporterCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=repertoire.csv")
                .body(csv);
    }

    @GetMapping(value = "/export.xlsx",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportExcel() throws IOException {
        byte[] xlsx = repertoireService.exporterExcel();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=repertoire.xlsx")
                .body(xlsx);
    }
}
