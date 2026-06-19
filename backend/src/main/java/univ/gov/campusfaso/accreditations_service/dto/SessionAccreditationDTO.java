package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SessionAccreditationDTO {
	private Long idSession;
	private String libelleSession;
	private String descriptionSession;
	private LocalDate dateOuverture;
	private LocalDate dateFermeture;
	private String dateOuvertureString;
	private String dateFermetureString;
	private AnneeDTO annee;
	
	
}
