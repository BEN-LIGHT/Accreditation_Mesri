package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeNotification;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeNotificationRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationPublisherTest {

    @Mock
    private EmailService emailService;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private TypeNotificationRepository typeNotificationRepository;

    @Mock
    private NotificationSseService notificationSseService;

    @InjectMocks
    private NotificationPublisher notificationPublisher;

    private DemandeAccreditation demandeAvecPromoteur(String email) {
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(1L);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail(email);
        demande.setPromoteur(promoteur);
        return demande;
    }

    @Test
    void notifierPromoteur_emailPresentEtTypeTrouve_envoieEmailPersisteEtPousseSse() {
        DemandeAccreditation demande = demandeAvecPromoteur("promoteur@mesri.bf");
        TypeNotification type = new TypeNotification();
        type.setLibelleTypeNotification("Information");
        Notification sauvee = new Notification();
        sauvee.setIdNotification(10L);

        when(typeNotificationRepository.findByLibelleTypeNotification("Information"))
                .thenReturn(Optional.of(type));
        when(notificationRepository.save(any(Notification.class))).thenReturn(sauvee);

        notificationPublisher.notifierPromoteur(demande, "Sujet", "Corps", "Information");

        verify(emailService).sendEmail("promoteur@mesri.bf", "Sujet", "Corps");
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getCanal()).isEqualTo("PROMOTEUR:promoteur@mesri.bf");
        verify(notificationSseService).pousser(anyString(), anyMap());
    }

    @Test
    void notifierPromoteur_emailAbsent_neEnvoiePasEmailEtNePousseAucunSse() {
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(2L);
        TypeNotification type = new TypeNotification();
        when(typeNotificationRepository.findByLibelleTypeNotification(any()))
                .thenReturn(Optional.of(type));
        Notification sauvee = new Notification();
        when(notificationRepository.save(any(Notification.class))).thenReturn(sauvee);

        notificationPublisher.notifierPromoteur(demande, "Sujet", "Corps", "Information");

        verify(emailService, never()).sendEmail(any(), any(), any());
        verify(notificationSseService, never()).pousser(any(), any());
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getCanal()).isNull();
    }

    @Test
    void notifierPromoteur_typeNonTrouveParLibelle_utiliseFallbackPremierType() {
        DemandeAccreditation demande = demandeAvecPromoteur("p@bf.bf");
        TypeNotification fallback = new TypeNotification();
        fallback.setLibelleTypeNotification("Autre");
        when(typeNotificationRepository.findByLibelleTypeNotification("Inconnu"))
                .thenReturn(Optional.empty());
        when(typeNotificationRepository.findAll()).thenReturn(List.of(fallback));
        when(notificationRepository.save(any(Notification.class))).thenReturn(new Notification());

        notificationPublisher.notifierPromoteur(demande, "Sujet", "Corps", "Inconnu");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getTypeNotification()).isEqualTo(fallback);
    }

    @Test
    void notifierPromoteur_exceptionPendantPersistance_estAvaleeSansPropagation() {
        DemandeAccreditation demande = demandeAvecPromoteur("p@bf.bf");
        when(typeNotificationRepository.findByLibelleTypeNotification(any()))
                .thenThrow(new RuntimeException("DB indisponible"));

        notificationPublisher.notifierPromoteur(demande, "Sujet", "Corps", "Information");

        verify(emailService).sendEmail("p@bf.bf", "Sujet", "Corps");
        verify(notificationSseService, never()).pousser(any(), any());
    }
}
