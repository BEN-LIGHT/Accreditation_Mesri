package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.dto.MiseAJourBrouillonRequest;
import univ.gov.campusfaso.dgri_accreditation.service.DemandeWorkflowService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoints du workflow de demande d'accréditation.
 * Chaque action correspond à une transition de la state machine.
 *
 * Règles de rôle :
 * - Le PROMOTEUR peut soumettre et renvoyer ses compléments.
 * - L'AGENT_INSTRUCTEUR (et l'ADMIN) prennent en charge, demandent des
 *   compléments, transmettent à la commission, uploadent les résultats
 *   et finalisent la décision.
 *
 * En mode ouvert (keycloak.enabled=false), ces annotations @PreAuthorize
 * sont inactives car aucun rôle n'est exigé par la chaîne de filtres.
 */
@Tag(name = "Workflow des demandes", description = "Transitions du cycle de vie d'une demande d'accréditation (soumission, instruction, compléments, commission, décision)")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.WORKFLOW_DEMANDES)
public class DemandeWorkflowController {

    private final DemandeWorkflowService workflowService;

    @Value("${file.upload.base-dir:accreditations/uploads}")
    private String uploadDir;

    @Autowired
    public DemandeWorkflowController(DemandeWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    /**
     * Création d'un brouillon "démo" depuis le frontend : prend juste un
     * libellé court et auto-instancie le Promoteur / Établissement /
     * Session liés. Pratique pour tester le workflow sans avoir d'abord
     * à créer un profil promoteur complet.
     *
     * À remplacer par un vrai formulaire multi-étapes une fois la fiche
     * promoteur et la fiche établissement câblées côté UI.
     */
    @PostMapping("/brouillon")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> creerBrouillon(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal Jwt jwt) {
        String libelle = body.getOrDefault("libelleDemande", "Nouveau dossier");
        String emailJwt = jwt != null ? jwt.getClaimAsString("email") : null;
        DemandeAccreditation demande = workflowService.creerBrouillonDemo(libelle, emailJwt);
        return ResponseEntity.ok(toReponse(demande));
    }

    /** Action promoteur : soumettre une demande en brouillon. */
    @PostMapping("/{id}/soumettre")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> soumettre(@PathVariable Long id) {
        DemandeAccreditation demande = workflowService.soumettre(id);
        return ResponseEntity.ok(toReponse(demande));
    }

    /**
     * Mise à jour fine d'un brouillon : persiste les champs remplis dans le
     * formulaire multi-étapes (promoteur, type de demande, établissement).
     * Tous les champs du body sont optionnels ; seuls les non-null sont appliqués.
     * Seules les demandes au statut BROUILLON sont modifiables par cette route.
     */
    @PutMapping("/{id}/brouillon")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> mettreAJourBrouillon(
            @PathVariable Long id,
            @RequestBody MiseAJourBrouillonRequest req) {
        DemandeAccreditation demande = workflowService.mettreAJourBrouillon(id, req);
        return ResponseEntity.ok(toReponse(demande));
    }

    /**
     * Action promoteur : supprimer définitivement un brouillon.
     * Sécurité MÉTIER : la suppression n'est autorisée que si le statut est
     * BROUILLON (vérifié dans le service). Une demande SOUMISE ou plus
     * avancée ne peut PAS être supprimée par ce canal — l'historique doit
     * rester traçable pour l'audit DGRI.
     *
     * NB : pas de @PreAuthorize ici, alignement avec les autres endpoints
     * DELETE du projet en mode dev. À ajouter quand on activera Keycloak :
     *     @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
     */
    @DeleteMapping("/{id}/brouillon")
    public ResponseEntity<Void> supprimerBrouillon(@PathVariable Long id) {
        workflowService.supprimerBrouillon(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Construit une réponse JSON sûre à partir de l'entité JPA :
     * on ne sérialise que les champs scalaires pour éviter une
     * LazyInitializationException ou un cycle Promoteur/Etablissement
     * lorsque Jackson essaie d'accéder aux relations chargées en LAZY.
     */
    private Map<String, Object> toReponse(DemandeAccreditation demande) {
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("idDemandeAccreditation", demande.getIdDemandeAccreditation());
        dto.put("libelleDemande", demande.getLibelleDemande());
        dto.put("statutDemande", demande.getStatutDemande());
        dto.put("dateSoumission", demande.getDateSoumission());
        return dto;
    }

    /** Action agent : prendre en charge le dossier soumis. */
    @PostMapping("/{id}/prendre-en-instruction")
    @PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> prendreEnInstruction(@PathVariable Long id) {
        return ResponseEntity.ok(toReponse(workflowService.prendreEnInstruction(id)));
    }

    /** Action agent : demander des compléments avec motif obligatoire. */
    @PostMapping("/{id}/demander-complements")
    @PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> demanderComplements(@PathVariable Long id,
                                                                    @RequestBody(required = false) Map<String, String> body,
                                                                    @RequestParam(value = "motif", required = false) String motifParam) {
        // Le motif peut arriver soit dans le body JSON soit en query-param.
        String motif = motifParam;
        if (motif == null && body != null) motif = body.get("motif");
        return ResponseEntity.ok(toReponse(workflowService.demanderComplements(id, motif)));
    }

    /** Action promoteur : renvoyer ses compléments. */
    @PostMapping("/{id}/soumettre-complements")
    public ResponseEntity<Map<String, Object>> soumettreComplements(@PathVariable Long id) {
        return ResponseEntity.ok(toReponse(workflowService.soumettreComplements(id)));
    }

    /** Action agent : transmettre le dossier à la commission (hors plateforme). */
    @PostMapping("/{id}/transmettre-commission")
    @PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> transmettre(@PathVariable Long id) {
        return ResponseEntity.ok(toReponse(workflowService.transmettreCommission(id)));
    }

    /** Action agent : upload des résultats (FAVORABLE / DEFAVORABLE). */
    @PostMapping("/{id}/uploader-resultats")
    @PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> uploaderResultats(@PathVariable Long id,
                                                                  @RequestParam EAvis avis) {
        DemandeAccreditation d = workflowService.uploaderResultats(id, avis);
        return ResponseEntity.ok(toReponse(d));
    }

    /**
     * Action agent : upload du PDF (ou autre) de la délibération de la
     * commission. Le fichier est stocké sur disque dans
     *   {uploadDir}/resultats/{idDemande}.{extension}
     * puis la transition de statut EN_EVALUATION → RESULTATS_UPLOADES est
     * appliquée avec l'avis fourni (FAVORABLE par défaut côté UI).
     *
     * Multipart attendu (Postman ou navigateur) :
     *   - fichier : la pièce déposée
     *   - avis    : FAVORABLE | DEFAVORABLE (queryparam)
     */
    @PostMapping("/{id}/uploader-resultats-fichier")
    @PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> uploaderResultatsFichier(@PathVariable Long id,
                                                                         @RequestPart("fichier") MultipartFile fichier,
                                                                         @RequestParam(value = "avis", defaultValue = "FAVORABLE") EAvis avis) throws IOException {
        if (fichier == null || fichier.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        // 1) Création du dossier de stockage si absent
        Path dossierResultats = Paths.get(uploadDir, "resultats");
        Files.createDirectories(dossierResultats);

        // 2) Détermination de l'extension à partir du nom d'origine
        String nomOrigine = fichier.getOriginalFilename();
        String extension = "";
        if (nomOrigine != null && nomOrigine.contains(".")) {
            extension = nomOrigine.substring(nomOrigine.lastIndexOf('.'));
        }
        Path cible = dossierResultats.resolve(id + extension);

        // 3) Écriture sur disque (remplace l'éventuel résultat précédent)
        try (java.io.InputStream in = fichier.getInputStream()) {
            Files.copy(in, cible, StandardCopyOption.REPLACE_EXISTING);
        }

        // 4) Transition workflow EN_EVALUATION → RESULTATS_UPLOADES
        DemandeAccreditation d = workflowService.uploaderResultats(id, avis);

        // 5) Formalisation en base du PV (auteur + date fiables, cf. ResultatDeliberation)
        workflowService.enregistrerResultatDeliberation(id, avis, cible.toString());

        Map<String, Object> reponse = toReponse(d);
        reponse.put("fichierResultats", cible.getFileName().toString());
        return ResponseEntity.ok(reponse);
    }

    /** Métadonnées (sans le fichier) du résultat de délibération courant d'une demande. */
    @GetMapping("/{id}/resultat-deliberation")
    public ResponseEntity<Map<String, Object>> resultatDeliberation(@PathVariable Long id) {
        return workflowService.obtenirResultatDeliberation(id)
                .map(r -> {
                    Map<String, Object> reponse = new LinkedHashMap<>();
                    reponse.put("decision", r.getDecision());
                    reponse.put("motif", r.getMotif());
                    reponse.put("uploadePar", r.getUploadePar());
                    reponse.put("uploadeLe", r.getUploadeLe());
                    return ResponseEntity.ok(reponse);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /** Historique des changements de statut d'une demande, du plus récent au plus ancien. */
    @GetMapping("/{id}/historique")
    public ResponseEntity<java.util.List<Map<String, Object>>> historique(@PathVariable Long id) {
        java.util.List<Map<String, Object>> reponse = workflowService.obtenirHistorique(id).stream()
                .map(h -> {
                    Map<String, Object> ligne = new LinkedHashMap<>();
                    ligne.put("ancienStatut", h.getAncienStatut());
                    ligne.put("nouveauStatut", h.getNouveauStatut());
                    ligne.put("dateChangement", h.getDateChangement());
                    ligne.put("commentaire", h.getCommentaire());
                    ligne.put("changedBy", h.getChangedBy());
                    return ligne;
                })
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(reponse);
    }

    /**
     * Champs dynamiques (diagramme : DONNES DYNAMYQUE) applicables au type
     * de demande du dossier, fusionnés avec les valeurs déjà soumises.
     */
    @GetMapping("/{id}/champs-dynamiques")
    public ResponseEntity<java.util.List<Map<String, Object>>> champsDynamiques(@PathVariable Long id) {
        return ResponseEntity.ok(workflowService.obtenirChampsDynamiques(id));
    }

    /**
     * Enregistre les valeurs soumises pour les champs dynamiques du dossier.
     * Body JSON : {"<idTemplate>": "valeur", ...}. Purement informatif —
     * aucun champ, même obligatoire, ne bloque la soumission.
     */
    @PutMapping("/{id}/champs-dynamiques")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Void> enregistrerChampsDynamiques(@PathVariable Long id,
                                                             @RequestBody Map<String, String> valeurs) {
        workflowService.enregistrerChampsDynamiques(id, valeurs);
        return ResponseEntity.noContent().build();
    }

    /**
     * Renvoie le fichier de résultats de délibération uploadé par l'agent.
     * Pratique pour le promoteur (consultation) et l'audit interne.
     */
    @GetMapping("/{id}/resultats-fichier")
    public ResponseEntity<Resource> telechargerResultatsFichier(@PathVariable Long id) {
        try {
            Path dossierResultats = Paths.get(uploadDir, "resultats");
            if (!Files.exists(dossierResultats)) {
                return ResponseEntity.notFound().build();
            }
            // On retrouve le fichier au prefix "{id}." (peu importe l'extension)
            Path trouve;
            try (java.util.stream.Stream<Path> stream = Files.list(dossierResultats)) {
                trouve = stream
                        .filter(p -> {
                            String name = p.getFileName().toString();
                            return name.equals(String.valueOf(id))
                                    || name.startsWith(id + ".");
                        })
                        .findFirst()
                        .orElse(null);
            }
            if (trouve == null) {
                return ResponseEntity.notFound().build();
            }
            Resource resource = new UrlResource(trouve.toUri());
            String contentType = Files.probeContentType(trouve);
            MediaType mediaType = contentType != null
                    ? MediaType.parseMediaType(contentType)
                    : MediaType.APPLICATION_OCTET_STREAM;
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + trouve.getFileName().toString() + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Action agent : finaliser la décision.
     * - Favorable : génère le PDF d'arrêté (QR + infos complètes) → statut ACCREDITEE.
     *   La notification au promoteur est INTENTIONNELLEMENT absente ici ;
     *   l'agent la déclenche explicitement via /notifier-promoteur.
     * - Défavorable : statut REJETEE + notif immédiate au promoteur.
     */
    @PostMapping("/{id}/finaliser")
    @PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> finaliser(@PathVariable Long id,
                                                          @RequestParam boolean favorable,
                                                          @RequestParam(required = false) String motif) {
        DemandeAccreditation d = workflowService.finaliserDecision(id, favorable, motif);
        Map<String, Object> reponse = toReponse(d);
        reponse.put("numeroAccreditation", d.getNumeroAccreditation());
        reponse.put("dateDecision", d.getDateDecision());
        reponse.put("dateValidite", d.getDateValidite());
        reponse.put("dateExpiration", d.getDateExpiration());
        return ResponseEntity.ok(reponse);
    }

    /**
     * Envoie la notification officielle au promoteur après accréditation.
     * Découplé de /finaliser pour laisser l'agent télécharger et vérifier
     * le PDF avant de notifier le promoteur.
     */
    @PostMapping("/{id}/notifier-promoteur")
    @PreAuthorize("hasAnyRole('AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> notifierPromoteur(@PathVariable Long id) {
        workflowService.notifierDecisionAccreditation(id);
        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("idDemande", id);
        reponse.put("message", "Promoteur notifié avec succès (email + tableau de bord).");
        return ResponseEntity.ok(reponse);
    }
}
