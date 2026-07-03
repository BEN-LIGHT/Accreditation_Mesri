package univ.gov.campusfaso.dgri_accreditation.service;

public interface EmailService {

    void sendEmail(String destinataire, String sujet, String contenu);

    void sendHtmlEmail(String destinataire, String sujet, String contenuHtml);
}
