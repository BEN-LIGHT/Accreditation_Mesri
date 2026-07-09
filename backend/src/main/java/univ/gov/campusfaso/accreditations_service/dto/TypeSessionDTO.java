package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TypeSessionDTO {
    private Long idTypeSession;
    private String libelleTypeSession;
    private String description;
}
