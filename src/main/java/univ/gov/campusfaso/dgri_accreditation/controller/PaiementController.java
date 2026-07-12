package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.FraisAnalyse;
import univ.gov.campusfaso.dgri_accreditation.entities.Paiement;
import univ.gov.campusfaso.dgri_accreditation.enums.EModePaiement;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.FraisAnalyseRepository;
import univ.gov.campusfaso.dgri_accreditation.service.DemandeWorkflowService;
import univ.gov.campusfaso.dgri_accreditation.service.paiement.FasoArzekaClient;
import univ.gov.campusfaso.dgri_accreditation.service.paiement.PaiementService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Endpoints de paiement des frais d'analyse.
 *
 * - POST /paiements/initier : appelé par le promoteur après dépôt
 * - POST /paiements/callback : appelé par Faso Arzéka après confirmation
 */
@Tag(name = "Paiement", description = "Endpoints Paiement")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.PAIEMENTS)
public class PaiementController {

    private final PaiementService paiementService;
    private final DemandeAccreditationRepository demandeRepository;
    private final DemandeWorkflowService workflowService;
    private final FraisAnalyseRepository fraisAnalyseRepository;
    private final FasoArzekaClient fasoArzekaClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public PaiementController(PaiementService paiementService,
                              DemandeAccreditationRepository demandeRepository,
                              DemandeWorkflowService workflowService,
                              FraisAnalyseRepository fraisAnalyseRepository,
                              FasoArzekaClient fasoArzekaClient,
                              ObjectMapper objectMapper) {
        this.paiementService = paiementService;
        this.demandeRepository = demandeRepository;
        this.workflowService = workflowService;
        this.fraisAnalyseRepository = fraisAnalyseRepository;
        this.fasoArzekaClient = fasoArzekaClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Montant des frais d'analyse applicables à une demande, déterminé par
     * SON TYPE (les tarifs sont paramétrés par type de demande, cf. V5).
     * Permet au frontend d'afficher le bon montant au lieu d'une valeur figée.
     */
    @GetMapping("/montant")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> montant(@RequestParam Long idDemande) {
        return demandeRepository.findById(idDemande).map(demande -> {
            Long idType = demande.getTypeDemande().getIdTypeDemande();
            FraisAnalyse frais = fraisAnalyseRepository
                    .findTopByTypeDemandeIdTypeDemandeAndDateEntreeVigueurLessThanEqualOrderByDateEntreeVigueurDesc(
                            idType, LocalDate.now())
                    .orElse(null);

            Map<String, Object> reponse = new LinkedHashMap<>();
            reponse.put("idDemande", idDemande);
            reponse.put("idTypeDemande", idType);
            reponse.put("libelleTypeDemande", demande.getTypeDemande().getLibelleTypeDemande());
            reponse.put("montant", frais != null ? frais.getMontant() : null);
            reponse.put("devise", "FCFA");
            return ResponseEntity.ok(reponse);
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Initiation par le promoteur : crée la transaction chez Faso Arzéka et
     * renvoie l'URL de paiement vers laquelle le frontend doit rediriger.
     * On NE sérialise PAS l'entité JPA brute (relations LAZY) : réponse Map.
     */
    @PostMapping("/initier")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> initier(@RequestParam Long idDemande,
                                                       @RequestParam EModePaiement mode) {
        return demandeRepository.findById(idDemande).map(d -> {
            Paiement paiement = paiementService.initierPaiement(d, mode);
            Map<String, Object> reponse = new LinkedHashMap<>();
            reponse.put("idPaiement", paiement.getIdPaiement());
            reponse.put("reference", paiement.getReferenceExterne());
            reponse.put("montant", paiement.getMontant());
            reponse.put("statutPaiement", paiement.getStatutPaiement());
            reponse.put("urlRedirection", paiement.getUrlRedirection());
            return ResponseEntity.ok(reponse);
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Callback Faso Arzéka (serveur-à-serveur). PUBLIC : l'agrégateur tape ici
     * sans Bearer token. L'authenticité est vérifiée par signature HMAC du
     * corps brut (en-tête X-FasoArzeka-Signature) — sauf en mode simulé où le
     * client renvoie toujours « authentique ».
     *
     * La référence peut arriver en query-param ou dans le corps JSON.
     */
    @PostMapping("/callback")
    public ResponseEntity<Map<String, Object>> callback(
            @RequestBody(required = false) String corpsBrut,
            @RequestParam(value = "reference", required = false) String referenceParam,
            @RequestHeader(value = "X-FasoArzeka-Signature", required = false) String signature) {

        if (!fasoArzekaClient.callbackEstAuthentique(corpsBrut, signature)) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Signature de callback invalide."));
        }

        String reference = referenceParam != null ? referenceParam : extraireReference(corpsBrut);
        if (reference == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Référence de paiement absente du callback."));
        }

        Paiement paiement = paiementService.confirmerPaiement(reference);
        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("reference", reference);
        reponse.put("statutPaiement", paiement.getStatutPaiement());
        return ResponseEntity.ok(reponse);
    }

    /**
     * Statut courant du paiement d'une demande. Sert au polling du frontend
     * sur la page de retour (après redirection depuis Faso Arzéka).
     */
    @GetMapping("/statut")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> statut(@RequestParam Long idDemande) {
        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("idDemande", idDemande);
        reponse.put("statutPaiement", paiementService.statutPourDemande(idDemande));
        return ResponseEntity.ok(reponse);
    }

    /** Historique des changements de statut du paiement d'une demande. */
    @GetMapping("/{idDemande}/historique")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<java.util.List<Map<String, Object>>> historique(@PathVariable Long idDemande) {
        java.util.List<Map<String, Object>> reponse = paiementService.obtenirHistorique(idDemande).stream()
                .map(h -> {
                    Map<String, Object> ligne = new LinkedHashMap<>();
                    ligne.put("ancienStatut", h.getAncienStatut());
                    ligne.put("nouveauStatut", h.getNouveauStatut());
                    ligne.put("dateChangement", h.getDateChangement());
                    ligne.put("commentaire", h.getCommentaire());
                    return ligne;
                })
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(reponse);
    }

    /** Extrait la référence d'un corps de callback JSON (clés usuelles). */
    private String extraireReference(String corpsBrut) {
        if (corpsBrut == null || corpsBrut.trim().isEmpty()) return null;
        try {
            Map<?, ?> body = objectMapper.readValue(corpsBrut, Map.class);
            for (String cle : new String[]{"reference", "transactionId", "id"}) {
                Object v = body.get(cle);
                if (v != null) return v.toString();
            }
        } catch (Exception ignore) {
            // Corps non JSON ou illisible : on renverra 400 plus haut.
        }
        return null;
    }

    /**
     * Simulation Faso Arzéka : initie un paiement pour une demande déjà
     * SOUMISE et le marque comme VALIDE. Le statut de la demande n'est
     * PAS modifié — la soumission est un acte distinct du paiement.
     *
     * Étapes :
     *   1. Création du paiement (EN_ATTENTE)
     *   2. Validation forcée (VALIDE + horodatage + audit)
     *
     * L'agent DGRI verra ensuite la demande dans sa file et pourra
     * déclencher l'instruction (PRENDRE_EN_INSTRUCTION).
     */
    @PostMapping("/simuler")
    @PreAuthorize("hasAnyRole('PROMOTEUR', 'AGENT_INSTRUCTEUR', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> simuler(@RequestParam Long idDemande,
                                                       @RequestParam EModePaiement mode) {
        return demandeRepository.findById(idDemande).map(demande -> {
            paiementService.initierPaiement(demande, mode);
            Paiement paiement = paiementService.simulerValidation(idDemande, mode);

            // On NE sérialise PAS l'entité JPA brute (relations LAZY ->
            // LazyInitializationException pendant le rendu Jackson, JSON
            // tronqué). On extrait uniquement les champs scalaires.
            Map<String, Object> reponse = new HashMap<>();
            reponse.put("idPaiement", paiement.getIdPaiement());
            reponse.put("statutPaiement", paiement.getStatutPaiement());
            reponse.put("modePaiement", paiement.getModePaiement());
            reponse.put("montant", paiement.getMontant());
            reponse.put("reference", paiement.getReferenceExterne());
            reponse.put("message",
                    "Paiement validé. Les frais d'analyse de votre dossier ont été réglés.");
            return ResponseEntity.ok(reponse);
        }).orElse(ResponseEntity.notFound().build());
    }
}
