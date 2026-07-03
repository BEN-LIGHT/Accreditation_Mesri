package univ.gov.campusfaso.dgri_accreditation.service;

public interface SmsService {

    void sendSms(String to, String message);

    void sendOtpSms(String to, String message);
}
