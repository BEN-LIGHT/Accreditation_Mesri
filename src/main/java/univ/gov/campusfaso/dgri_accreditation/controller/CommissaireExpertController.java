package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.dto.AffectationDossierDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.CommissaireExpertDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.EvaluerAffectationRequest;
import univ.gov.campusfaso.dgri_accreditation.service.AffectationDossierService;
import univ.gov.campusfaso.dgri_accreditation.service.CommissaireExpertService;
import univ.gov.campusfaso.dgri_accreditation.service.DemandeWorkflowService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller REST pour la gestion des commissaires experts.
 *
 * Endpoints CRUD et métier pour créer, consulter, mettre à jour et supprimer
 * les commissaires de la commission d'évaluation.
 *
 * Accès réservé aux administrateurs (ADMIN).
 */
@Tag(name = "CommissaireExpert", description = "Endpoints CommissaireExpert")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + "/commissaires-experts")
@AllArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CommissaireExpertController {

    private static final String KEY_SUCCESS = "success";
    private static final String KEY_COUNT = "count";
    private static final String KEY_SPECIALITE = "specialite";
    private static final String KEY_MESSAGE = "message";

    private final CommissaireExpertService commissaireExpertService;
    private final AffectationDossierService affectationDossierService;
    private final DemandeWorkflowService workflowService;

    /**
     * Récupère tous les commissaires experts.
     *
     * @return Liste de tous les commissaires
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCommissaires() {
        List<CommissaireExpertDTO> commissaires = commissaireExpertService.findAll();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put("data", commissaires);
        response.put(KEY_COUNT, commissaires.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère tous les commissaires actifs.
     *
     * @return Liste des commissaires avec statut actif = true
     */
    @GetMapping("/actifs")
    public ResponseEntity<Map<String, Object>> getAllCommissairesActifs() {
        List<CommissaireExpertDTO> commissaires = commissaireExpertService.findAllActifs();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put("data", commissaires);
        response.put(KEY_COUNT, commissaires.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les commissaires par domaine d'expertise.
     *
     * @param specialite Le domaine d'expertise à rechercher
     * @return Liste des commissaires avec cette spécialité
     */
    @GetMapping("/specialite/{specialite}")
    public ResponseEntity<Map<String, Object>> getCommissairesBySpecialite(@PathVariable String specialite) {
        List<CommissaireExpertDTO> commissaires = commissaireExpertService.findBySpecialite(specialite);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_SPECIALITE, specialite);
        response.put("data", commissaires);
        response.put(KEY_COUNT, commissaires.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les commissaires actifs d'un domaine d'expertise spécifique.
     * Utile pour affecter des dossiers aux commissaires compétents et disponibles.
     *
     * @param specialite Le domaine d'expertise
     * @return Liste des commissaires actifs de ce domaine
     */
    @GetMapping("/specialite/{specialite}/actifs")
    public ResponseEntity<Map<String, Object>> getCommissairesActifsBySpecialite(@PathVariable String specialite) {
        List<CommissaireExpertDTO> commissaires = commissaireExpertService.findBySpecialiteAndActif(specialite);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_SPECIALITE, specialite);
        response.put("data", commissaires);
        response.put(KEY_COUNT, commissaires.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère un commissaire par son ID.
     *
     * @param id L'identifiant du commissaire
     * @return Le commissaire correspondant
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCommissaireById(@PathVariable Long id) {
        CommissaireExpertDTO commissaire = commissaireExpertService.findById(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, commissaire != null);
        response.put("data", commissaire);
        return ResponseEntity.ok(response);
    }

    /**
     * Crée un nouveau commissaire expert.
     *
     * @param commissaireExpertDTO Les données du commissaire à créer
     * @return Le commissaire créé avec son ID généré
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createCommissaire(@Valid @RequestBody CommissaireExpertDTO commissaireExpertDTO) {
        CommissaireExpertDTO created = commissaireExpertService.create(commissaireExpertDTO);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_MESSAGE, "Commissaire créé avec succès");
        response.put("data", created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Met à jour un commissaire existant.
     *
     * @param id L'identifiant du commissaire
     * @param commissaireExpertDTO Les nouvelles données
     * @return Le commissaire mis à jour
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateCommissaire(@PathVariable Long id,
                                               @Valid @RequestBody CommissaireExpertDTO commissaireExpertDTO) {
        CommissaireExpertDTO updated = commissaireExpertService.update(id, commissaireExpertDTO);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_MESSAGE, "Commissaire mis à jour avec succès");
        response.put("data", updated);
        return ResponseEntity.ok(response);
    }

    /**
     * Active un commissaire (change son statut à actif = true).
     * Permet au commissaire de consulter et d'exporter les dossiers.
     *
     * @param id L'identifiant du commissaire
     * @return Le commissaire activé
     */
    @PatchMapping("/{id}/activate")
    public ResponseEntity<Map<String, Object>> activateCommissaire(@PathVariable Long id) {
        CommissaireExpertDTO activated = commissaireExpertService.activate(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_MESSAGE, "Commissaire activé avec succès");
        response.put("data", activated);
        return ResponseEntity.ok(response);
    }

    /**
     * Désactive un commissaire (change son statut à actif = false).
     * Le commissaire perd l'accès à la plateforme et aux dossiers.
     *
     * @param id L'identifiant du commissaire
     * @return Le commissaire désactivé
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateCommissaire(@PathVariable Long id) {
        CommissaireExpertDTO deactivated = commissaireExpertService.deactivate(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_MESSAGE, "Commissaire désactivé avec succès");
        response.put("data", deactivated);
        return ResponseEntity.ok(response);
    }

    /**
     * Supprime un commissaire.
     *
     * @param id L'identifiant du commissaire à supprimer
     * @return Message de confirmation
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteCommissaire(@PathVariable Long id) {
        commissaireExpertService.delete(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_MESSAGE, "Commissaire supprimé avec succès");
        return ResponseEntity.ok(response);
    }

    /**
     * Vérifie si un commissaire est actif.
     * Endpoint de diagnostic/vérification.
     *
     * @param id L'identifiant du commissaire
     * @return true si actif, false sinon
     */
    @GetMapping("/{id}/is-active")
    public ResponseEntity<Map<String, Object>> isCommissaireActive(@PathVariable Long id) {
        boolean isActive = commissaireExpertService.isActive(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put("id", id);
        response.put("isActive", isActive);
        return ResponseEntity.ok(response);
    }

    /**
     * Compte le nombre de commissaires pour une spécialité donnée.
     *
     * @param specialite Le domaine d'expertise
     * @return Nombre de commissaires pour ce domaine
     */
    @GetMapping("/specialite/{specialite}/count")
    public ResponseEntity<Map<String, Object>> countBySpecialite(@PathVariable String specialite) {
        long count = commissaireExpertService.countBySpecialite(specialite);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_SPECIALITE, specialite);
        response.put(KEY_COUNT, count);
        return ResponseEntity.ok(response);
    }

    /**
     * Affecte un dossier à un commissaire pour analyse approfondie.
     * Réservé à l'ADMIN et à l'AGENT_INSTRUCTEUR (le PreAuthorize de classe
     * réserve le reste du controller à l'ADMIN, on l'assouplit ici).
     */
    @PostMapping("/{idCommissaire}/affectations")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT_INSTRUCTEUR')")
    public ResponseEntity<Map<String, Object>> affecter(@PathVariable Long idCommissaire, @RequestParam Long idDemande) {
        AffectationDossierDTO affectation = affectationDossierService.affecter(idCommissaire, idDemande);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_MESSAGE, "Dossier affecté au commissaire avec succès");
        response.put("data", affectation);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** Dossiers affectés à un commissaire donné (vue ADMIN / agent). */
    @GetMapping("/{idCommissaire}/affectations")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT_INSTRUCTEUR')")
    public ResponseEntity<Map<String, Object>> affectationsDuCommissaire(@PathVariable Long idCommissaire) {
        List<AffectationDossierDTO> affectations = affectationDossierService.findByCommissaire(idCommissaire);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put("data", affectations);
        response.put(KEY_COUNT, affectations.size());
        return ResponseEntity.ok(response);
    }

    /** Dossiers affectés au commissaire actuellement connecté. */
    @GetMapping("/moi/affectations")
    @PreAuthorize("hasRole('COMMISSAIRE_EXPERT')")
    public ResponseEntity<Map<String, Object>> mesAffectations(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        List<AffectationDossierDTO> affectations = affectationDossierService.findMesAffectations(email);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put("data", affectations);
        response.put(KEY_COUNT, affectations.size());
        return ResponseEntity.ok(response);
    }

    /** Le commissaire soumet son analyse approfondie (avis + commentaire) sur un dossier affecté. */
    @PostMapping("/affectations/{idAffectation}/evaluer")
    @PreAuthorize("hasRole('COMMISSAIRE_EXPERT')")
    public ResponseEntity<Map<String, Object>> evaluer(@PathVariable Long idAffectation,
                                      @RequestBody EvaluerAffectationRequest requete) {
        EAvis avis = requete != null ? requete.getAvis() : null;
        String commentaire = requete != null ? requete.getCommentaire() : null;
        AffectationDossierDTO affectation = affectationDossierService.evaluer(idAffectation, avis, commentaire);
        // Fait basculer le dossier lui-même (génère l'arrêté si favorable, ou
        // rejette avec motif) — lève DossierDejaTraiteException (409) si un
        // autre commissaire a déjà tranché entre-temps.
        DemandeAccreditation demande = workflowService.validerParCommissaire(
                affectation.getDemande().getIdDemande(), avis, commentaire);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(KEY_SUCCESS, true);
        response.put(KEY_MESSAGE, "Analyse soumise avec succès");
        response.put("data", affectation);
        // Champs de décision exposés ici (comme pour l'agent sur /finaliser)
        // pour permettre au frontend d'afficher le numéro d'arrêté et son
        // téléchargement en cas d'avis favorable, ou le motif en cas de rejet.
        response.put("statutDemande", demande.getStatutDemande());
        response.put("numeroAccreditation", demande.getNumeroAccreditation());
        response.put("dateDecision", demande.getDateDecision());
        response.put("dateValidite", demande.getDateValidite());
        response.put("dateExpiration", demande.getDateExpiration());
        response.put("motifRejet", demande.getMotifRejet());
        return ResponseEntity.ok(response);
    }
}
