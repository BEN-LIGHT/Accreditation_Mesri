package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeEtablissementDTO {

	private Long idTypeEtablissement;

	@NotBlank(message = "Le libellé du type d'établissement est obligatoire")
	private String libelleTypeEtablissement;

	private String description;

}
