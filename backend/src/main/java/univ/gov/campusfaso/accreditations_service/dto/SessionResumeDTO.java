package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Version allégée d'une session (id + libellé), utilisée dans les listes
 * légères de dossiers (DemandeResumeDTO) pour afficher "ce dossier appartient
 * à telle session" sans embarquer tout le graphe SessionAccreditationDTO.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionResumeDTO {
    private Long idSession;
    private String libelleSession;
}
