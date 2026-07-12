package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EquipeDTO {
    private Long idEquipe;

    @NotBlank(message = "Le libellé de l'équipe est obligatoire")
    private String libelleEquipe;

    private String description;
    private TypeEquipeDTO typeEquipe;
    private PromoteurDTO promoteur;
}
