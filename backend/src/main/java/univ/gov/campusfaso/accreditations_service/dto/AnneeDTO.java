package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AnneeDTO {
	
	private Long idAnnee;
	private String libelleAnnee;
	private List<SessionAccreditationDTO> sessionAccreditationDTOS;
	private List<DossierSuiviDTO> dossierSuiviDTOS;
	
}
