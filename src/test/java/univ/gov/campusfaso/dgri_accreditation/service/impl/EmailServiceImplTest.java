package univ.gov.campusfaso.dgri_accreditation.service.impl;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailServiceImpl emailServiceAvecMailSender;
    private EmailServiceImpl emailServiceSansMailSender;

    @BeforeEach
    void setUp() {
        emailServiceAvecMailSender = new EmailServiceImpl(mailSender);
        ReflectionTestUtils.setField(emailServiceAvecMailSender, "emailFrom", "noreply@campusfaso.bf");
        ReflectionTestUtils.setField(emailServiceAvecMailSender, "emailEnabled", true);

        emailServiceSansMailSender = new EmailServiceImpl(null);
        ReflectionTestUtils.setField(emailServiceSansMailSender, "emailFrom", "noreply@campusfaso.bf");
        ReflectionTestUtils.setField(emailServiceSansMailSender, "emailEnabled", true);
    }

    @Test
    void init_sansMailSender_neLancePasException() {
        assertThatCode(() -> emailServiceSansMailSender.init()).doesNotThrowAnyException();
    }

    @Test
    void init_avecMailSender_neLancePasException() {
        assertThatCode(() -> emailServiceAvecMailSender.init()).doesNotThrowAnyException();
    }

    @Test
    void sendEmail_emailDesactive_neSendPas() {
        ReflectionTestUtils.setField(emailServiceAvecMailSender, "emailEnabled", false);

        emailServiceAvecMailSender.sendEmail("dest@bf.bf", "Sujet", "Corps");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendEmail_mailSenderNull_neSendPas() {
        assertThatCode(() -> emailServiceSansMailSender.sendEmail("dest@bf.bf", "Sujet", "Corps"))
                .doesNotThrowAnyException();
    }

    @Test
    void sendEmail_destinataireNull_neSendPas() {
        emailServiceAvecMailSender.sendEmail(null, "Sujet", "Corps");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendEmail_destinataireVide_neSendPas() {
        emailServiceAvecMailSender.sendEmail("   ", "Sujet", "Corps");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendEmail_valide_envoieSimpleMailMessage() {
        emailServiceAvecMailSender.sendEmail("dest@bf.bf", "Sujet", "Corps");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendHtmlEmail_emailDesactive_neSendPas() {
        ReflectionTestUtils.setField(emailServiceAvecMailSender, "emailEnabled", false);

        emailServiceAvecMailSender.sendHtmlEmail("dest@bf.bf", "Sujet", "<p>Corps</p>");

        verify(mailSender, never()).createMimeMessage();
    }

    @Test
    void sendHtmlEmail_mailSenderNull_neSendPas() {
        assertThatCode(() -> emailServiceSansMailSender.sendHtmlEmail("dest@bf.bf", "Sujet", "<p>Corps</p>"))
                .doesNotThrowAnyException();
    }

    @Test
    void sendHtmlEmail_destinataireNull_neSendPas() {
        emailServiceAvecMailSender.sendHtmlEmail(null, "Sujet", "<p>Corps</p>");

        verify(mailSender, never()).createMimeMessage();
    }

    @Test
    void sendHtmlEmail_destinataireVide_neSendPas() {
        emailServiceAvecMailSender.sendHtmlEmail("  ", "Sujet", "<p>Corps</p>");

        verify(mailSender, never()).createMimeMessage();
    }

    @Test
    void sendHtmlEmail_valide_envoieMimeMessage() {
        MimeMessage mimeMessage = new MimeMessage(Session.getDefaultInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailServiceAvecMailSender.sendHtmlEmail("dest@bf.bf", "Sujet", "<p>Corps</p>");

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_erreurConstruction_lanceIllegalStateException() {
        when(mailSender.createMimeMessage()).thenThrow(new RuntimeException("panne SMTP"));

        assertThatThrownBy(() -> emailServiceAvecMailSender.sendHtmlEmail("dest@bf.bf", "Sujet", "<p>Corps</p>"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Erreur envoi email HTML");
    }
}
