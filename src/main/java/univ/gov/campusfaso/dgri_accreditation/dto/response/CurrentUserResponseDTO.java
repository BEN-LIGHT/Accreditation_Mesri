package univ.gov.campusfaso.dgri_accreditation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserResponseDTO {

    private String userId;
    private String email;
    private String familyName;
    private String givenName;
    private String preferredUsername;
    private List<String> roles;
    private Map<String, Object> claims;
}
