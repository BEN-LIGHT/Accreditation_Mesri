package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.CreateDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeResumeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DocumentIncompletException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.entities.RenouvellementDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.RenouvellementDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.service.DemandeAccreditationService;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "DemandeAccredidation", description = "Endpoints DemandeAccredidation")
@RestController
@RequiredArgsConstructor
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.DEMANDE_ACCREDITATION)
@Slf4j
public class DemandeAccredidationController {

    private final DemandeAccreditationService demandeAccreditationService;
    private final RenouvellementDemandeRepository renouvellementDemandeRepository;

    @GetMapping()
    public ResponseEntity<List<DemandeAccreditationDTO>> getAllDemandeAccreditations() {
        List<DemandeAccreditationDTO> demandeAccreditationDTOS = demandeAccreditationService.findAll();
        return ResponseEntity.ok(demandeAccreditationDTOS);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DemandeAccreditationDTO> getDemandeAccreditationById(@PathVariable Long id) throws ResourceNotFoundException, DtoNullException {
        DemandeAccreditationDTO demandeAccreditationDTO = demandeAccreditationService.findById(id);
        return ResponseEntity.ok(demandeAccreditationDTO);
    }

    /**
     * Autres dossiers du même promoteur que la demande {@code id}
     * (portefeuille promoteur) — utile à l'agent instructeur pour retrouver
     * l'historique/les renouvellements d'un même promoteur depuis un dossier
     * en cours d'instruction.
     */
    @GetMapping("/{id}/autres-dossiers-promoteur")
    public ResponseEntity<List<DemandeResumeDTO>> getAutresDossiersDuPromoteur(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(demandeAccreditationService.findAutresDossiersDuPromoteur(id));
    }

    /**
     * Historique des renouvellements d'accréditation du dossier, du plus
     * récent au plus ancien (diagramme : "RENOUVELLEMENT DEMANDE").
     */
    @GetMapping("/{id}/renouvellements")
    public ResponseEntity<List<Map<String, Object>>> getRenouvellements(@PathVariable Long id) {
        List<Map<String, Object>> reponse = renouvellementDemandeRepository
                .findByDemandeAccreditationIdDemandeAccreditationOrderByDateRenouvellementDesc(id)
                .stream()
                .map(this::toReponseRenouvellement)
                .collect(Collectors.toList());
        return ResponseEntity.ok(reponse);
    }

    private Map<String, Object> toReponseRenouvellement(RenouvellementDemande r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idRenouvellement", r.getIdRenouvellement());
        m.put("libelle", r.getLibelle());
        m.put("ancienNumeroAccreditation", r.getAncienNumeroAccreditation());
        m.put("nouveauNumeroAccreditation", r.getNouveauNumeroAccreditation());
        m.put("description", r.getDescription());
        m.put("dateRenouvellement", r.getDateRenouvellement());
        m.put("renouvelePar", r.getRenouvelePar());
        return m;
    }

    @PostMapping("/depot")
    public ResponseEntity<String> createDemandeAccreditation(
            @RequestPart("createDemandeAccreditationDTO") CreateDemandeDTO createDemandeAccreditationDTO,
            @RequestPart("documentsJoints") MultipartFile[] documentsJoints,
            @RequestPart("metadata") Map<String, String> metadata,
            HttpServletRequest request) throws IOException, DocumentIncompletException, FileNotSupportedException, ResourceNotFoundException, DtoNullException {
        if (createDemandeAccreditationDTO == null) {
            return ResponseEntity.badRequest().body("Il y a des informations manquantes.");
        }

        if (documentsJoints == null || documentsJoints.length == 0) {
            return ResponseEntity.badRequest().body("Aucun document joint n'a été envoyé.");
        }

        if (metadata == null || metadata.isEmpty()) {
            return ResponseEntity.badRequest().body("Les métadonnées sont manquantes.");
        }

        for (MultipartFile file : documentsJoints) {
            String typeDocument = metadata.get(file.getOriginalFilename());
            log.debug("Dépôt — fichier '{}' → type '{}'", file.getOriginalFilename(), typeDocument);
            if (typeDocument == null) {
                return ResponseEntity.badRequest().body(
                        "Aucune métadonnée trouvée pour le fichier : " + file.getOriginalFilename()
                );
            }
        }
        String creationOk = demandeAccreditationService.createDemandeAccreditation(createDemandeAccreditationDTO, documentsJoints, metadata, request);
        return new ResponseEntity<>(creationOk, HttpStatus.CREATED);
    }

    @PostMapping("/simpleCreation")
    public ResponseEntity<DemandeAccreditationDTO> createDemandeAccreditationSimple(@RequestBody DemandeAccreditationDTO createDemandeAccreditationDTO) throws ResourceNotFoundException, DtoNullException {
        DemandeAccreditationDTO demandeAccreditationDTO = demandeAccreditationService.createSimple(createDemandeAccreditationDTO);
        return new ResponseEntity<>(demandeAccreditationDTO, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DemandeAccreditationDTO> updateDemandeAccreditation(@PathVariable Long id, @RequestBody DemandeAccreditationDTO updateDemandeAccreditationDTO) throws ResourceNotFoundException, DtoNullException {
        DemandeAccreditationDTO demandeAccreditationDTO = demandeAccreditationService.update(id, updateDemandeAccreditationDTO);
        return ResponseEntity.ok(demandeAccreditationDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDemandeAccreditation(@PathVariable Long id) throws ResourceNotFoundException {
        demandeAccreditationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Export CSV des données d'un dossier (cahier §5 : exportabilité agent).
     * Ce CSV est servi à l'agent DGRI une fois qu'il a validé l'instruction —
     * il peut le transmettre à la commission ou l'archiver hors plateforme.
     *
     * Format : 2 colonnes "Champ;Valeur". Encodage UTF-8 avec BOM pour
     * qu'Excel l'ouvre correctement avec les accents.
     */
    @GetMapping(value = "/{id}/export.csv", produces = "text/csv; charset=UTF-8")
    public ResponseEntity<byte[]> exporterCsv(@PathVariable Long id) throws ResourceNotFoundException, DtoNullException {
        DemandeAccreditationDTO d = demandeAccreditationService.findById(id);
        StringBuilder csv = new StringBuilder();
        // BOM UTF-8 explicite : indispensable pour qu'Excel détecte
        // correctement l'encodage et affiche les accents. On utilise
        // l'échappement ﻿ plutôt qu'un caractère littéral (fiable
        // quel que soit l'encodage du fichier source Java).
        csv.append('﻿');
        csv.append("Champ;Valeur\r\n");
        ligne(csv, "ID demande", d.getIdDemandeAccreditation());
        ligne(csv, "Libellé", d.getLibelleDemande());
        ligne(csv, "Statut", d.getStatutDemande());
        ligne(csv, "Avis", d.getAvis());
        ligne(csv, "Date soumission", d.getDateSoumissionString());
        if (d.getTypeDemande() != null) {
            ligne(csv, "Type demande", d.getTypeDemande().getLibelleTypeDemande());
        }
        if (d.getPromoteur() != null) {
            ligne(csv, "Promoteur - Nom", d.getPromoteur().getNomPromoteur());
            ligne(csv, "Promoteur - Prénom", d.getPromoteur().getPrenomPromoteur());
            ligne(csv, "Promoteur - Email", d.getPromoteur().getEmail());
            ligne(csv, "Promoteur - Téléphone", d.getPromoteur().getTelephone());
        }
        if (d.getEtablissement() != null) {
            ligne(csv, "Établissement - Nom", d.getEtablissement().getNomEtablissement());
            ligne(csv, "Établissement - Sigle", d.getEtablissement().getSigle());
            ligne(csv, "Établissement - Région", d.getEtablissement().getRegion());
            ligne(csv, "Établissement - Commune", d.getEtablissement().getCommune());
            ligne(csv, "Établissement - Email", d.getEtablissement().getEmailEtablissement());
        }

        // Sérialisation en bytes UTF-8 : on retourne byte[] plutôt que
        // String pour garantir que Spring n'effectue PAS de double
        // conversion d'encodage (qui corromprait les caractères accentués
        // et le BOM selon la config par défaut du serveur).
        byte[] body = csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition",
                        "attachment; filename=\"dossier-" + id + ".csv\"")
                .body(body);
    }

    /** Échappe simplement les ; et " pour rester compatible CSV de base. */
    private static void ligne(StringBuilder sb, String cle, Object valeur) {
        String v = valeur == null ? "" : valeur.toString().replace("\"", "\"\"");
        if (v.contains(";") || v.contains("\n") || v.contains("\"")) {
            v = "\"" + v + "\"";
        }
        // \r\n : fin de ligne CSV standard (compat Windows/Excel).
        sb.append(cle).append(';').append(v).append("\r\n");
    }
}
