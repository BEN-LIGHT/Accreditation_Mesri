package univ.gov.campusfaso.dgri_accreditation.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "dgri.accreditation.sms")
public class SmsProperties {

    private String baseUrl = "https://api2.campusfaso.bf:9284/service/api/sms-proxy";
    private String apiKey;
    private String callerService = "dgri-accreditation";
}
