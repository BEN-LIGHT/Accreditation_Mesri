package univ.gov.campusfaso.accreditations_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gère les connexions SSE (Server-Sent Events) pour les notifications
 * temps-réel.
 *
 * Chaque utilisateur connecté ouvre une connexion persistante :
 *   - Promoteur : canal = "PROMOTEUR:<email>"
 *   - Agent     : canal = "AGENT"  (reçoit toutes les notifications agents)
 *
 * L'émetteur est retiré de la map en cas de timeout, erreur ou fermeture.
 */
@Service
public class NotificationSseService {

    private static final Logger log = LoggerFactory.getLogger(NotificationSseService.class);

    // Clé = canal, valeur = émetteur SSE actif
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    // Durée de vie max d'un émetteur : 30 minutes (Long.MAX_VALUE en prod)
    private static final long TIMEOUT_MS = 30 * 60 * 1000L;

    /** Abonne un utilisateur à son canal SSE et retourne l'émetteur. */
    public SseEmitter abonner(String canal) {
        SseEmitter emitter = new SseEmitter(TIMEOUT_MS);

        emitter.onCompletion(() -> {
            emitters.remove(canal);
            log.debug("SSE canal {} fermé (completion)", canal);
        });
        emitter.onTimeout(() -> {
            emitters.remove(canal);
            log.debug("SSE canal {} expiré (timeout)", canal);
        });
        emitter.onError(e -> {
            emitters.remove(canal);
            log.debug("SSE canal {} erreur : {}", canal, e.getMessage());
        });

        emitters.put(canal, emitter);

        // Ping initial pour confirmer la connexion côté client.
        try {
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            emitters.remove(canal);
        }

        log.info("SSE : nouvel abonné sur canal '{}'", canal);
        return emitter;
    }

    /**
     * Envoie une notification à un canal précis.
     * Si le canal n'est pas connecté, l'appel est ignoré silencieusement.
     */
    public void pousser(String canal, Map<String, Object> payload) {
        SseEmitter emitter = emitters.get(canal);
        if (emitter == null) return;
        try {
            emitter.send(SseEmitter.event().name("notification").data(payload));
        } catch (IOException e) {
            emitters.remove(canal);
            log.debug("SSE : envoi échoué sur canal '{}', connexion retirée", canal);
        }
    }

    /**
     * Diffuse une notification à tous les agents connectés
     * (canaux dont la clé commence par "AGENT").
     */
    public void diffuserAgents(Map<String, Object> payload) {
        emitters.forEach((canal, emitter) -> {
            if (canal.startsWith("AGENT")) {
                try {
                    emitter.send(SseEmitter.event().name("notification").data(payload));
                } catch (IOException e) {
                    emitters.remove(canal);
                }
            }
        });
    }

    /** Canal d'un promoteur à partir de son email. */
    public static String canalPromoteur(String email) {
        return "PROMOTEUR:" + email;
    }

    /** Canal générique agent (un username agent pour distinguer les connexions). */
    public static String canalAgent(String username) {
        return "AGENT:" + username;
    }

    /** Canal d'un commissaire expert à partir de son email. */
    public static String canalCommissaire(String email) {
        return "COMMISSAIRE:" + email;
    }
}
