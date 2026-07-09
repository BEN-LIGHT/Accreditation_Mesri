package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EquipeDTO {
    private Long idEquipe;
    private String libelleEquipe;
    private String description;
    private TypeEquipeDTO typeEquipe;
    private PromoteurDTO promoteur;
}
