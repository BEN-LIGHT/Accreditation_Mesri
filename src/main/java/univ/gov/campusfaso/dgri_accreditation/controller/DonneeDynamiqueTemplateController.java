package univ.gov.campusfaso.dgri_accreditation.controller;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.DonneeDynamiqueTemplate;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.ETypeDonnee;
import univ.gov.campusfaso.dgri_accreditation.repositories.DonneeDynamiqueTemplateRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CRUD admin des champs dynamiques par type de demande (diagramme :
 * "DONNES DYNAMYQUE", TYPE DEMANDE --contient--> DONNES DYNAMYQUE).
 *
 * Les valeurs soumises par dossier sont gérées séparément par
 * {@link DemandeWorkflowController}.
 */
@Tag(name = "DonneeDynamiqueTemplate", description = "Endpoints DonneeDynamiqueTemplate")
@RestController
@RequestMapping(EndpointConfig.URI_PREFIX + EndpointConfig.CHAMPS_DYNAMIQUES)
public class DonneeDynamiqueTemplateController {

    private final DonneeDynamiqueTemplateRepository repository;
    private final TypeDemandeRepository typeDemandeRepository;

    @Autowired
    public DonneeDynamiqueTemplateController(DonneeDynamiqueTemplateRepository repository,
                                             TypeDemandeRepository typeDemandeRepository) {
        this.repository = repository;
        this.typeDemandeRepository = typeDemandeRepository;
    }

    /** Liste les champs dynamiques, filtrés par type de demande si précisé. */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> liste(
            @RequestParam(required = false) Long idTypeDemande) {
        List<DonneeDynamiqueTemplate> templates = idTypeDemande != null
                ? repository.findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(idTypeDemande)
                : repository.findAll();
        return ResponseEntity.ok(templates.stream().map(this::toReponse).collect(Collectors.toList()));
    }

    /**
     * Création d'un champ dynamique. Body JSON :
     *   {
     *     "idTypeDemande": 1,
     *     "typeDonnee": "TEXTE",
     *     "obligatoire": true,
     *     "intitule": "Nombre d'enseignants permanents",
     *     "description": "...",
     *     "ordreAffichage": 1,
     *     "semantique": "nombre_enseignants",
     *     "nombreFichier": null,
     *     "peutAjouterDescription": false
     *   }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> creer(@RequestBody Map<String, Object> body) {
        Object idTypeRaw = body.get("idTypeDemande");
        String typeDonneeRaw = (String) body.get("typeDonnee");
        String intitule = (String) body.get("intitule");
        if (idTypeRaw == null || typeDonneeRaw == null || intitule == null || intitule.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.singletonMap(
                    "message", "Champs requis : idTypeDemande, typeDonnee, intitule"));
        }
        Long idType = ((Number) idTypeRaw).longValue();
        TypeDemande td = typeDemandeRepository.findById(idType).orElse(null);
        if (td == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap(
                    "message", "Type de demande introuvable : " + idType));
        }

        DonneeDynamiqueTemplate t = new DonneeDynamiqueTemplate();
        t.setTypeDemande(td);
        t.setTypeDonnee(ETypeDonnee.valueOf(typeDonneeRaw));
        t.setIntitule(intitule);
        t.setDescription((String) body.get("description"));
        t.setObligatoire(Boolean.TRUE.equals(body.get("obligatoire")));
        Object ordre = body.get("ordreAffichage");
        t.setOrdreAffichage(ordre != null ? ((Number) ordre).intValue() : 0);
        t.setSemantique((String) body.get("semantique"));
        Object nbFichier = body.get("nombreFichier");
        t.setNombreFichier(nbFichier != null ? ((Number) nbFichier).intValue() : null);
        t.setPeutAjouterDescription(Boolean.TRUE.equals(body.get("peutAjouterDescription")));

        DonneeDynamiqueTemplate enregistre = repository.save(t);
        return ResponseEntity.status(HttpStatus.CREATED).body(toReponse(enregistre));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> toReponse(DonneeDynamiqueTemplate t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idDonneeDynamiqueTemplate", t.getIdDonneeDynamiqueTemplate());
        m.put("typeDonnee", t.getTypeDonnee());
        m.put("obligatoire", t.isObligatoire());
        m.put("intitule", t.getIntitule());
        m.put("description", t.getDescription());
        m.put("ordreAffichage", t.getOrdreAffichage());
        m.put("semantique", t.getSemantique());
        m.put("nombreFichier", t.getNombreFichier());
        m.put("peutAjouterDescription", t.isPeutAjouterDescription());
        if (t.getTypeDemande() != null) {
            m.put("idTypeDemande", t.getTypeDemande().getIdTypeDemande());
            m.put("libelleTypeDemande", t.getTypeDemande().getLibelleTypeDemande());
        }
        return m;
    }
}
