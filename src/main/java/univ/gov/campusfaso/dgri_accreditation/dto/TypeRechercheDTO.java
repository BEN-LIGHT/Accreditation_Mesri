package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeRechercheDTO {

	private Long idTypeRecherche;

	@NotBlank(message = "Le libellé du type de recherche est obligatoire")
	private String libelleTypeRecherche;

	private String description;
}
