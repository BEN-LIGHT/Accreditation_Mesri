package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;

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
