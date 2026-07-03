package univ.gov.campusfaso.dgri_accreditation.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SmsRequestDTO {

    private String to;
    private String message;
    private String callerService;
    private String priority;
    private Boolean international;
    private Boolean otp;
}
