package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.NotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeNotification;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.service.EmailService;
import univ.gov.campusfaso.dgri_accreditation.service.NotificationSseService;
import univ.gov.campusfaso.dgri_accreditation.service.NotificationService;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.NOTIFICATION;

    @Mock
    private NotificationService notificationService;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private NotificationSseService sseService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private NotificationController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private Notification uneNotification(Long id, String canal) {
        Notification n = new Notification();
        n.setIdNotification(id);
        n.setMessage("Nouvelle notification");
        n.setDateEnvoi(Instant.parse("2026-01-01T00:00:00Z"));
        n.setCanal(canal);
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(7L);
        n.setDemandeAccreditation(demande);
        TypeNotification type = new TypeNotification();
        type.setLibelleTypeNotification("Information");
        n.setTypeNotification(type);
        return n;
    }

    // ------------------------------------------------------------------
    // endpoints historiques (CRUD)
    // ------------------------------------------------------------------

    @Test
    void getAllNotifications_retourne200() throws Exception {
        when(notificationService.findAll()).thenReturn(List.of(new NotificationDTO()));

        mockMvc.perform(get(BASE)).andExpect(status().isOk());
    }

    @Test
    void getNotificationById_retourne200() throws Exception {
        NotificationDTO dto = new NotificationDTO();
        dto.setIdNotification(1L);
        when(notificationService.findById(1L)).thenReturn(dto);

        mockMvc.perform(get(BASE + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idNotification").value(1));
    }

    @Test
    void createNotification_retourne201() throws Exception {
        NotificationDTO cree = new NotificationDTO();
        cree.setIdNotification(1L);
        when(notificationService.create(any(NotificationDTO.class))).thenReturn(cree);

        mockMvc.perform(post(BASE).contentType("application/json").content("{\"message\":\"Test\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void updateNotification_retourne200() throws Exception {
        NotificationDTO maj = new NotificationDTO();
        maj.setIdNotification(1L);
        when(notificationService.update(eq(1L), any(NotificationDTO.class))).thenReturn(maj);

        mockMvc.perform(put(BASE + "/1").contentType("application/json").content("{\"idNotification\":1}"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteNotification_retourne204() throws Exception {
        mockMvc.perform(delete(BASE + "/1")).andExpect(status().isNoContent());
    }

    // ------------------------------------------------------------------
    // stream (SSE)
    // ------------------------------------------------------------------

    @Test
    void stream_delegueAuServiceSseAvecLeCanalFourni() {
        org.springframework.web.servlet.mvc.method.annotation.SseEmitter emitter =
                new org.springframework.web.servlet.mvc.method.annotation.SseEmitter();
        when(sseService.abonner("AGENT:agent1")).thenReturn(emitter);

        org.springframework.web.servlet.mvc.method.annotation.SseEmitter resultat = controller.stream("AGENT:agent1");

        org.assertj.core.api.Assertions.assertThat(resultat).isSameAs(emitter);
    }

    // ------------------------------------------------------------------
    // mes-notifications / mes-notifications-commissaire / mes-notifications-agent
    // ------------------------------------------------------------------

    @Test
    void mesNotifications_mappeLesChampsAttendus() throws Exception {
        when(notificationRepository.findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc("p@bf.bf"))
                .thenReturn(List.of(uneNotification(1L, "PROMOTEUR:p@bf.bf")));

        mockMvc.perform(get(BASE + "/mes-notifications").param("email", "p@bf.bf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].idDemande").value(7))
                .andExpect(jsonPath("$[0].typeLibelle").value("Information"));
    }

    @Test
    void mesNotifications_sansDemandeNiType_champsNuls() throws Exception {
        Notification n = new Notification();
        n.setIdNotification(2L);
        n.setDateEnvoi(Instant.parse("2026-01-01T00:00:00Z"));
        when(notificationRepository.findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc("p@bf.bf"))
                .thenReturn(List.of(n));

        mockMvc.perform(get(BASE + "/mes-notifications").param("email", "p@bf.bf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idDemande").doesNotExist())
                .andExpect(jsonPath("$[0].typeLibelle").doesNotExist());
    }

    @Test
    void mesNotificationsCommissaire_utiliseLeCanalCommissaire() throws Exception {
        when(notificationRepository.findTop20ByCanalOrderByDateEnvoiDesc("COMMISSAIRE:c@bf.bf"))
                .thenReturn(List.of(uneNotification(3L, "COMMISSAIRE:c@bf.bf")));

        mockMvc.perform(get(BASE + "/mes-notifications-commissaire").param("email", "c@bf.bf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3));
    }

    @Test
    void mesNotificationsAgent_retourne200() throws Exception {
        when(notificationRepository.findTop20AgentOrderByDateEnvoiDesc())
                .thenReturn(List.of(uneNotification(4L, "AGENT:agent1")));

        mockMvc.perform(get(BASE + "/mes-notifications-agent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(4));
    }

    // ------------------------------------------------------------------
    // marquerLue / toutMarquerLu / toutMarquerLuCommissaire
    // ------------------------------------------------------------------

    @Test
    void marquerLue_notificationTrouvee_laMarqueLueEtSauvegarde() throws Exception {
        Notification n = uneNotification(1L, "AGENT:a1");
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(n));

        mockMvc.perform(put(BASE + "/1/lue")).andExpect(status().isNoContent());

        org.assertj.core.api.Assertions.assertThat(n.isLu()).isTrue();
        verify(notificationRepository).save(n);
    }

    @Test
    void marquerLue_notificationIntrouvable_neSauvegardeRien() throws Exception {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put(BASE + "/99/lue")).andExpect(status().isNoContent());

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void toutMarquerLu_marqueToutesLesNotificationsDuPromoteur() throws Exception {
        Notification n1 = uneNotification(1L, "PROMOTEUR:p@bf.bf");
        Notification n2 = uneNotification(2L, "PROMOTEUR:p@bf.bf");
        when(notificationRepository.findTop20ByDemandeAccreditation_Promoteur_EmailOrderByDateEnvoiDesc("p@bf.bf"))
                .thenReturn(List.of(n1, n2));

        mockMvc.perform(put(BASE + "/tout-lire").param("email", "p@bf.bf")).andExpect(status().isNoContent());

        org.assertj.core.api.Assertions.assertThat(n1.isLu()).isTrue();
        org.assertj.core.api.Assertions.assertThat(n2.isLu()).isTrue();
        verify(notificationRepository).saveAll(List.of(n1, n2));
    }

    @Test
    void toutMarquerLuCommissaire_marqueToutesLesNotificationsDuCommissaire() throws Exception {
        Notification n1 = uneNotification(1L, "COMMISSAIRE:c@bf.bf");
        when(notificationRepository.findTop20ByCanalOrderByDateEnvoiDesc("COMMISSAIRE:c@bf.bf"))
                .thenReturn(List.of(n1));

        mockMvc.perform(put(BASE + "/tout-lire-commissaire").param("email", "c@bf.bf"))
                .andExpect(status().isNoContent());

        org.assertj.core.api.Assertions.assertThat(n1.isLu()).isTrue();
    }

    // ------------------------------------------------------------------
    // testEmail
    // ------------------------------------------------------------------

    @Test
    void testEmail_envoiReussi_retourne200() throws Exception {
        mockMvc.perform(post(BASE + "/test-email").param("to", "dest@bf.bf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("OK"))
                .andExpect(jsonPath("$.message").value("Email envoyé à dest@bf.bf"));
    }

    @Test
    void testEmail_echecEnvoi_retourne500AvecErreur() throws Exception {
        doThrow(new RuntimeException("SMTP indisponible"))
                .when(emailService).sendEmail(anyString(), anyString(), anyString());

        mockMvc.perform(post(BASE + "/test-email").param("to", "dest@bf.bf"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.statut").value("ECHEC"))
                .andExpect(jsonPath("$.erreur").value("RuntimeException"))
                .andExpect(jsonPath("$.message").value("SMTP indisponible"));
    }
}
