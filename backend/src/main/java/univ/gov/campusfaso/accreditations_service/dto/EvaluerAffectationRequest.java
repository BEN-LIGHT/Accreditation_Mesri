package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;

/** Corps de la requête de soumission d'analyse approfondie par un commissaire. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluerAffectationRequest {
    private EAvis avis;
    private String commentaire;
}
