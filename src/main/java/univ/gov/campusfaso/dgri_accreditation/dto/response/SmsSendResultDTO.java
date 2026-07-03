package univ.gov.campusfaso.dgri_accreditation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsSendResultDTO {

    private String messageId;
    private String status;
}
