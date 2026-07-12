package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeNotificationDTO {
    private Long idTypeNotification;

    @NotBlank(message = "Le libellé du type de notification est obligatoire")
    private String libelleTypeNotification;
}
