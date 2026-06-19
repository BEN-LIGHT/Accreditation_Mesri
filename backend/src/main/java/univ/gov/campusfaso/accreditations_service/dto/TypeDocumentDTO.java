package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeDocumentDTO {
	
	private Long idTypeDocument;
	@NotBlank(message = "Le libellé ne doit pas être null")
	private String libelleTypeDocument;
}
