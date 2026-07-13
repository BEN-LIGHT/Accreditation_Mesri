package univ.gov.campusfaso.dgri_accreditation.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.service.EmailService;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.from:noreply@campusfaso.bf}")
    private String emailFrom;

    @Value("${app.email.enabled:true}")
    private boolean emailEnabled;

    @Autowired
    public EmailServiceImpl(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @PostConstruct
    public void init() {
        if (mailSender == null) {
            log.warn("JavaMailSender non configuré. Définissez MAIL_PASSWORD pour activer l'envoi d'emails.");
        }
    }

    @Override
    @Async("emailTaskExecutor")
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 2000, multiplier = 2), retryFor = Exception.class)
    public void sendEmail(String destinataire, String sujet, String contenu) {
        if (!emailEnabled || mailSender == null) {
            log.debug("Email non envoyé (désactivé ou non configuré) : {}", destinataire);
            return;
        }
        if (destinataire == null || destinataire.isBlank()) {
            log.warn("Destinataire email vide");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(emailFrom);
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(contenu);
        mailSender.send(message);
        log.info("Email envoyé à {}", destinataire);
    }

    @Override
    @Async("emailTaskExecutor")
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 2000, multiplier = 2), retryFor = Exception.class)
    public void sendHtmlEmail(String destinataire, String sujet, String contenuHtml) {
        if (!emailEnabled || mailSender == null) {
            return;
        }
        if (destinataire == null || destinataire.isBlank()) {
            return;
        }

        try {
            var mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject(sujet);
            helper.setText(contenuHtml, true);
            mailSender.send(mimeMessage);
            log.info("Email HTML envoyé à {}", destinataire);
        } catch (Exception e) {
            throw new IllegalStateException("Erreur envoi email HTML : " + e.getMessage(), e);
        }
    }
}
