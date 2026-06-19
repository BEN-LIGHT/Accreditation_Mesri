package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter

public class NotificationDTO {
	
	private Long idNotification;
	private String message;
	private Instant dateEnvoi;
	private String dateEnvoiString;
	private TypeNotificationDTO typeNotification;
	private DemandeAccreditationDTO demandeAccreditation;
	private List<DocumentDTO> documentDTOS;
	
}
