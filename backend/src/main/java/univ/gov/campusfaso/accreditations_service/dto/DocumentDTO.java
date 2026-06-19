package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.time.Instant;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter

public class DocumentDTO {
	
	private Long idDocument;
	private String nomDocument;
	private Instant dateDepot;
	private String dateDepotString;
	private String lienDocument;
	private TypeDocumentDTO typeDocument;
	private NotificationDTO notification;
	private DossierSuiviDTO dossierSuivi;
	private DemandeAccreditationDTO demandeAccreditation;
	
}
