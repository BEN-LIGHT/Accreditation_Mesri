package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class NotificationSseServiceTest {

    private final NotificationSseService service = new NotificationSseService();

    @SuppressWarnings("unchecked")
    private Map<String, SseEmitter> emitters() throws Exception {
        Field field = NotificationSseService.class.getDeclaredField("emitters");
        field.setAccessible(true);
        return (Map<String, SseEmitter>) field.get(service);
    }

    @Test
    void abonner_ajouteLeCanalDansLaMap() throws Exception {
        SseEmitter emitter = service.abonner("PROMOTEUR:test@bf.bf");

        assertThat(emitter).isNotNull();
        assertThat(emitters()).containsKey("PROMOTEUR:test@bf.bf");
    }

    @Test
    void pousser_canalConnecte_envoieAuBonEmitter() throws Exception {
        service.abonner("AGENT:agent1");
        SseEmitter mockEmitter = mock(SseEmitter.class);
        emitters().put("AGENT:agent1", mockEmitter);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", "test");
        service.pousser("AGENT:agent1", payload);

        verify(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));
    }

    @Test
    void pousser_canalInconnu_neFaitRien() throws Exception {
        Map<String, Object> payload = Map.of("message", "test");

        assertThatCode(() -> service.pousser("CANAL:inexistant", payload)).doesNotThrowAnyException();
        assertThat(emitters()).doesNotContainKey("CANAL:inexistant");
    }

    @Test
    void pousser_envoiEchoue_retireLeCanalDeLaMap() throws Exception {
        service.abonner("PROMOTEUR:erreur@bf.bf");
        SseEmitter mockEmitter = mock(SseEmitter.class);
        doThrow(new IOException("connexion perdue")).when(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));
        emitters().put("PROMOTEUR:erreur@bf.bf", mockEmitter);

        service.pousser("PROMOTEUR:erreur@bf.bf", Map.of("message", "x"));

        assertThat(emitters()).doesNotContainKey("PROMOTEUR:erreur@bf.bf");
    }

    @Test
    void diffuserAgents_pousseUniquementAuxCanauxAgent() throws Exception {
        service.abonner("AGENT:agent1");
        service.abonner("PROMOTEUR:promoteur1");
        SseEmitter mockAgent = mock(SseEmitter.class);
        SseEmitter mockPromoteur = mock(SseEmitter.class);
        emitters().put("AGENT:agent1", mockAgent);
        emitters().put("PROMOTEUR:promoteur1", mockPromoteur);

        service.diffuserAgents(Map.of("message", "diffusion"));

        verify(mockAgent).send(any(SseEmitter.SseEventBuilder.class));
        verify(mockPromoteur, never()).send(any(SseEmitter.SseEventBuilder.class));
    }

    @Test
    void diffuserAgents_envoiEchoue_retireLeCanalDeLaMap() throws Exception {
        service.abonner("AGENT:agent2");
        SseEmitter mockEmitter = mock(SseEmitter.class);
        doThrow(new IOException("perdu")).when(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));
        emitters().put("AGENT:agent2", mockEmitter);

        service.diffuserAgents(Map.of("message", "x"));

        assertThat(emitters()).doesNotContainKey("AGENT:agent2");
    }

    @Test
    void canalPromoteur_formateAvecPrefixe() {
        assertThat(NotificationSseService.canalPromoteur("p@bf.bf")).isEqualTo("PROMOTEUR:p@bf.bf");
    }

    @Test
    void canalAgent_formateAvecPrefixe() {
        assertThat(NotificationSseService.canalAgent("agent1")).isEqualTo("AGENT:agent1");
    }

    @Test
    void canalCommissaire_formateAvecPrefixe() {
        assertThat(NotificationSseService.canalCommissaire("c@bf.bf")).isEqualTo("COMMISSAIRE:c@bf.bf");
    }
}
