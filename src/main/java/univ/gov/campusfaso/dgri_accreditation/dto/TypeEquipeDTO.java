package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeEquipeDTO {
    private Long idTypeEquipe;

    @NotBlank(message = "Le libellé du type d'équipe est obligatoire")
    private String libelleTypeEquipe;

    private Integer nombrePersonne;
    private TypeEtablissementDTO typeEtablissement;
}
