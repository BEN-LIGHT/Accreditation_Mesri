package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeRechercheDTO {
	
	private Long idTypeRecherche;

	private String libelleTypeRecherche;

	private String description;
}
