package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ResponsableEtablissementDTO {

	private Long idResponsableEtablissement;

	@NotBlank(message = "Le nom du responsable est obligatoire")
	private String nom;

	@NotBlank(message = "Le prénom du responsable est obligatoire")
	private String prenom;

	private String titre;
	private String gradeResponsable;

	@NotNull(message = "La date de nomination est obligatoire")
	private LocalDate dateNomination;
	private String dateNominationString;
	private String telephone;

	@NotBlank(message = "L'email du responsable est obligatoire")
	@Email(message = "L'email du responsable n'est pas valide")
	private String email;

	private EtablissementDTO etablissement;

}
