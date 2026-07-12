package univ.gov.campusfaso.dgri_accreditation.exceptions;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handler des exceptions METIER du domaine accreditation.
 *
 * <p>{@code @Order(0)} : precedence PLUS FORTE que le {@link GlobalExceptionHandler}
 * d'Ulrich ({@code @Order(1)}). Sans cela, le catch-all {@code @ExceptionHandler(Exception.class)}
 * d'Ulrich capterait ces exceptions metier en 500. Ici on leur rend leur statut
 * 4xx specifique.
 *
 * <p>Ce handler ne couvre QUE les exceptions propres au domaine et ne chevauche
 * AUCUN type gere par {@code GlobalExceptionHandler} (ResourceNotFoundException,
 * validation, integrite, etc. restent la propriete d'Ulrich). Le fichier
 * d'Ulrich n'est pas modifie : les deux advices coexistent.
 */
@RestControllerAdvice
@Order(0)
public class DomainExceptionHandler {

    private Map<String, Object> corps(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("message", message);
        return body;
    }

    /** RG-04 : action refusee car les frais d'analyse ne sont pas regles. */
    @ExceptionHandler(PaiementRequisException.class)
    public ResponseEntity<Map<String, Object>> handlePaiementRequis(PaiementRequisException e) {
        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                .body(corps(HttpStatus.PAYMENT_REQUIRED, e.getMessage()));
    }

    /** Transition de statut non autorisee par la state machine du workflow. */
    @ExceptionHandler(TransitionInterditeException.class)
    public ResponseEntity<Map<String, Object>> handleTransitionInterdite(TransitionInterditeException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(corps(HttpStatus.CONFLICT, e.getMessage()));
    }

    /** RG-03 : criteres d'eligibilite obligatoires non satisfaits (+ liste). */
    @ExceptionHandler(CritereNonSatisfaitException.class)
    public ResponseEntity<Map<String, Object>> handleCritereNonSatisfait(CritereNonSatisfaitException e) {
        Map<String, Object> body = corps(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        body.put("criteresManquants", e.getCriteresManquants());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
    }

    /** RG-07 : tentative d'accreditation sans proces-verbal de deliberation. */
    @ExceptionHandler(PvRequisException.class)
    public ResponseEntity<Map<String, Object>> handlePvRequis(PvRequisException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(corps(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage()));
    }

    /** Aucune session d'accreditation OUVERTE pour accueillir un nouveau depot. */
    @ExceptionHandler(SessionIndisponibleException.class)
    public ResponseEntity<Map<String, Object>> handleSessionIndisponible(SessionIndisponibleException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(corps(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage()));
    }

    /** Dossier deja traite par un autre commissaire / agent. */
    @ExceptionHandler(DossierDejaTraiteException.class)
    public ResponseEntity<Map<String, Object>> handleDossierDejaTraite(DossierDejaTraiteException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(corps(HttpStatus.CONFLICT, e.getMessage()));
    }

    /** Precondition documentaire non remplie a la soumission. */
    @ExceptionHandler(DocumentIncompletException.class)
    public ResponseEntity<Map<String, Object>> handleDocumentIncomplet(DocumentIncompletException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(corps(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage()));
    }

    /** Fichier de type non supporte. */
    @ExceptionHandler(FileNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleFileNotSupported(FileNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(corps(HttpStatus.BAD_REQUEST, e.getMessage()));
    }

    /** DTO obligatoire absent dans la requete. */
    @ExceptionHandler(DtoNullException.class)
    public ResponseEntity<Map<String, Object>> handleDtoNull(DtoNullException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(corps(HttpStatus.BAD_REQUEST, e.getMessage()));
    }
}
