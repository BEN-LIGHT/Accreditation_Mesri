package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeEquipeDTO {
    private Long idTypeEquipe;
    private String libelleTypeEquipe;
    private Integer nombrePersonne;
    private TypeEtablissementDTO typeEtablissement;
}
