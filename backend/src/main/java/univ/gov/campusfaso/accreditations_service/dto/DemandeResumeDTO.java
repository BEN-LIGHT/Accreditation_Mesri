package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;

/**
 * Ligne allégée d'une demande pour le tableau « demandes récentes » du
 * tableau de bord. Volontairement minimal (pas tout le graphe d'objets).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeResumeDTO {

    private Long idDemande;
    private String libelle;
    /** Libellé du type de demande (peut être null). */
    private String type;
    /** Date de soumission formatée (null si brouillon non soumis). */
    private String dateDepot;
    private EStatutDemande statut;
    /** Session à laquelle le dossier est rattaché (visible promoteur/agent/commissaire). */
    private SessionResumeDTO session;
}
