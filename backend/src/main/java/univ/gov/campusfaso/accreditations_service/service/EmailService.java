package univ.gov.campusfaso.accreditations_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envoie les emails de notification aux acteurs du workflow (cahier §7.3).
 *
 * Utilise Spring Mail. En cas d'échec d'envoi, l'erreur est journalisée
 * mais n'interrompt PAS la transaction métier : un défaut email ne doit
 * jamais empêcher la mise à jour d'un dossier.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@mesri.gov.bf}")
    private String expediteur;

    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envoie un email texte simple. Les modèles HTML viendront en V2 du service.
     */
    public void envoyer(String destinataire, String sujet, String corps) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(expediteur);
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(corps);
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Echec de l'envoi d'email a {} : {}", destinataire, e.getMessage());
        }
    }

    /**
     * Variante STRICTE pour le diagnostic : propage l'exception en cas d'échec
     * (contrairement à {@link #envoyer} qui l'avale). Réservée à l'endpoint de
     * test de configuration SMTP — ne pas utiliser dans le workflow métier.
     */
    public void envoyerOuLever(String destinataire, String sujet, String corps) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(expediteur);
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(corps);
        mailSender.send(message);
    }
}
