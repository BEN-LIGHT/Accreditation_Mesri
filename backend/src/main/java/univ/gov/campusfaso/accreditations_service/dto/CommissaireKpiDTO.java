package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ligne de KPI d'activité d'un commissaire expert, pour le tableau de bord
 * ADMIN / AGENT_INSTRUCTEUR (nombre de dossiers affectés vs évalués).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommissaireKpiDTO {

    private Long idCommissaire;
    private String specialite;
    private long nbAffectations;
    private long nbEvaluees;
    /** Pourcentage de dossiers évalués parmi les affectés (0-100). */
    private double tauxEvaluation;
}
