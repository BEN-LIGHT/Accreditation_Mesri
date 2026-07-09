package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PromoteurDTO {
	
	private Long idPromoteur;
	private String nomPromoteur;
	private String prenomPromoteur;
	private String gradePromoteur;
	private String telephone;
	private String email;
	private String adresse;
	private String typePromoteur;
	
}
