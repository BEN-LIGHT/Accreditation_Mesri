package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ResponsableEtablissementDTO {
	
	private Long idResponsableEtablissement;
	private String nom;
	private String prenom;
	private String titre;
	private String gradeResponsable;
	private LocalDate dateNomination;
	private String dateNominationString;
	private String telephone;
	private String email;
	private EtablissementDTO etablissement;
	
}
