package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DossierSuiviDTO {
	
	private Long idDossierSuivi;
	private String libelleDossierSuivi;
	private String description;
	private EtablissementDTO etablissement;
	private AnneeDTO annee;
	
}
