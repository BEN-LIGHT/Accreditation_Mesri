package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PromoteurDTO {

	private Long idPromoteur;

	@NotBlank(message = "Le nom du promoteur est obligatoire")
	private String nomPromoteur;

	@NotBlank(message = "Le prénom du promoteur est obligatoire")
	private String prenomPromoteur;

	private String gradePromoteur;
	private String telephone;

	@NotBlank(message = "L'email du promoteur est obligatoire")
	@Email(message = "L'email du promoteur n'est pas valide")
	private String email;

	private String adresse;
	private String typePromoteur;

}
