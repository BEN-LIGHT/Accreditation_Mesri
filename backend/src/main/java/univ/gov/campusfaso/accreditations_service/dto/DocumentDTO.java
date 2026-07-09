package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutValidationDocument;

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
	private EStatutValidationDocument statutValidation;
	private String commentaireValidation;
	private String validePar;
	private Instant dateValidation;
	private TypeDocumentDTO typeDocument;
	private NotificationDTO notification;
	private DossierSuiviDTO dossierSuivi;
	private DemandeAccreditationDTO demandeAccreditation;

}
