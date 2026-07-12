package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeDemandeDTO {
	private Long idTypeDemande;

	@NotBlank(message = "Le libellé du type de demande est obligatoire")
	private String libelleTypeDemande;

}
