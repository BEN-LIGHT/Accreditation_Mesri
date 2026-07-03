package univ.gov.campusfaso.dgri_accreditation.client;

import univ.gov.campusfaso.dgri_accreditation.dto.request.SmsRequestDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.response.SmsApiResponseDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class SmsProxyClient {

    private final WebClient smsProxyWebClient;

    public SmsProxyClient(@Qualifier("smsProxyWebClient") WebClient smsProxyWebClient) {
        this.smsProxyWebClient = smsProxyWebClient;
    }

    public SmsApiResponseDTO sendSms(SmsRequestDTO request) {
        return smsProxyWebClient.post()
                .uri("/api/sms/send")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(SmsApiResponseDTO.class)
                .block();
    }
}
