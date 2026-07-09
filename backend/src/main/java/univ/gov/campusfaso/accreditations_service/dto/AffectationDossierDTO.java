package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutAffectation;

import java.time.Instant;

/**
 * Vue légère d'une affectation de dossier à un commissaire expert, pour
 * l'analyse approfondie (cahier §2 — commission d'évaluation).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AffectationDossierDTO {

    private Long idAffectation;
    private Long idCommissaire;
    private String specialiteCommissaire;
    private DemandeResumeDTO demande;
    private Instant dateAffectation;
    private EStatutAffectation statutAffectation;
    private EAvis avis;
    private String commentaire;
    private Instant dateEvaluation;
}
