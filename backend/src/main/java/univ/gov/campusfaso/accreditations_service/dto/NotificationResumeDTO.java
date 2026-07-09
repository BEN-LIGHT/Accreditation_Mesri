package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Vue allégée d'une notification pour le tableau de bord.
 *
 * Volontairement minimal (pas de graphe d'objets complet comme
 * {@link NotificationDTO}) : on ne renvoie que ce qu'affiche le panneau
 * "Notifications récentes".
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResumeDTO {

    private Long idNotification;
    private String message;
    private String dateEnvoiString;
    /** Libellé du type ("Information", "Action requise", "Décision finale"). */
    private String type;
    private Long idDemande;
    private String libelleDemande;
}
