package univ.gov.campusfaso.dgri_accreditation.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import univ.gov.campusfaso.dgri_accreditation.client.SmsProxyClient;
import univ.gov.campusfaso.dgri_accreditation.config.SmsProperties;
import univ.gov.campusfaso.dgri_accreditation.dto.request.SmsRequestDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.response.SmsApiResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.service.SmsService;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsServiceImpl implements SmsService {

    private final SmsProxyClient smsProxyClient;
    private final SmsProperties smsProperties;

    @Override
    @Async("notificationTaskExecutor")
    public void sendSms(String to, String message) {
        sendSmsInternal(to, message, false);
    }

    @Override
    @Async("notificationTaskExecutor")
    public void sendOtpSms(String to, String message) {
        sendSmsInternal(to, message, true);
    }

    private void sendSmsInternal(String to, String message, boolean otp) {
        try {
            if (!StringUtils.hasText(smsProperties.getApiKey())) {
                log.error("Clé API SMS non configurée (dgri.accreditation.sms.api-key)");
                return;
            }

            SmsRequestDTO request = SmsRequestDTO.builder()
                    .to(to)
                    .message(message)
                    .callerService(smsProperties.getCallerService())
                    .priority(otp ? "HIGH" : "NORMAL")
                    .otp(otp)
                    .build();

            SmsApiResponseDTO response = smsProxyClient.sendSms(request);
            if (response != null && response.isSuccess()) {
                log.info("SMS envoyé avec succès à {}", to);
            } else {
                String errorMessage = response != null ? response.getMessage() : "Réponse vide du proxy SMS";
                log.error("Échec envoi SMS à {} : {}", to, errorMessage);
            }
        } catch (Exception e) {
            log.error("Erreur envoi SMS à {} : {}", to, e.getMessage(), e);
        }
    }
}
