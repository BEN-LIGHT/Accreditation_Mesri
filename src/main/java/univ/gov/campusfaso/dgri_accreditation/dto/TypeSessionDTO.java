package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeSessionDTO {
    private Long idTypeSession;

    @NotBlank(message = "Le libellé du type de session est obligatoire")
    private String libelleTypeSession;

    private String description;
}
