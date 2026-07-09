package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeEtablissementDTO {
	
	private Long idTypeEtablissement;

	private String libelleTypeEtablissement;

	private String description;

}
