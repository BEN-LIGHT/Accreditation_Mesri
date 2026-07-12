package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutValidationDocument;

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
