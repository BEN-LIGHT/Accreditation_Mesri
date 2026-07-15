package univ.gov.campusfaso.dgri_accreditation.exceptions;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;
import univ.gov.campusfaso.dgri_accreditation.enums.ERole;
import univ.gov.campusfaso.dgri_accreditation.security.exception.AccessDeniedException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        setField(handler, "activeProfile", "dev");
        setField(handler, "exposeDetail", true);
    }

    // ------------------------------------------------------------------
    // Handlers "simples"
    // ------------------------------------------------------------------

    @Test
    void handleNoResourceFoundException_returns404() {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/inconnu", new HttpHeaders());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleNoResourceFoundException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).contains("L'endpoint demandé n'existe pas");
    }

    @Test
    void handleResourceNotFoundException_withMessage_returns404() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleResourceNotFoundException(new ResourceNotFoundException("Promoteur introuvable"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).isEqualTo("Promoteur introuvable");
        assertThat(response.getBody().details()).isNotNull();
    }

    @Test
    void handleResourceNotFoundException_nullMessage_usesDefaultMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException((String) null);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleResourceNotFoundException(ex);

        assertThat(response.getBody().message()).isEqualTo("Ressource non trouvée");
    }

    @Test
    void handleDataNotFoundException_withMessage_returns404() {
        DataNotFoundException ex = new DataNotFoundException("Introuvable", "desc", 404, LocalDateTime.now());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataNotFoundException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).isEqualTo("Introuvable");
    }

    @Test
    void handleDataNotFoundException_nullMessage_usesDefaultMessage() {
        DataNotFoundException ex = new DataNotFoundException(null, "desc", 404, LocalDateTime.now());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataNotFoundException(ex);

        assertThat(response.getBody().message()).isEqualTo("Données non trouvées");
    }

    @Test
    void handleBadRequestException_returns400() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleBadRequestException(new BadRequestException("Requete invalide"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).isEqualTo("Requete invalide");
    }

    @Test
    void handleValidationExceptions_returnsFieldErrorsMap() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("promoteurDTO", "email", "doit etre renseigne");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<Map<String, Object>> response = handler.handleValidationExceptions(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("message", "Erreur de validation");
        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) response.getBody().get("errors");
        assertThat(errors).containsEntry("email", "doit etre renseigne");
    }

    @Test
    void handleOptimisticLockingFailureException_returns409() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler
                .handleOptimisticLockingFailureException(new OptimisticLockingFailureException("conflit"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().message()).contains("modifiée par un autre utilisateur");
    }

    @Test
    void handleConstraintViolationException_returns400() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler
                .handleConstraintViolationException(new ConstraintViolationException("invalide", null));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).contains("ne respectent pas les contraintes");
    }

    @Test
    void handleEntityNotFoundException_withMessage_returns404() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleEntityNotFoundException(new EntityNotFoundException("Entite absente"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).isEqualTo("Entite absente");
    }

    @Test
    void handleEntityNotFoundException_nullMessage_usesDefaultMessage() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleEntityNotFoundException(new EntityNotFoundException());

        assertThat(response.getBody().message()).isEqualTo("Entité non trouvée");
    }

    // ------------------------------------------------------------------
    // handleIllegalArgumentException : branches message null / enum / normal
    // ------------------------------------------------------------------

    @Test
    void handleIllegalArgumentException_normalMessage_isKeptAsIs() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleIllegalArgumentException(new IllegalArgumentException("Pas de id requis"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).isEqualTo("Pas de id requis");
    }

    @Test
    void handleIllegalArgumentException_nullMessage_usesDefaultMessage() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleIllegalArgumentException(new IllegalArgumentException());

        assertThat(response.getBody().message()).isEqualTo("Argument invalide");
    }

    @Test
    void handleIllegalArgumentException_enumMessage_isRewritten() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleIllegalArgumentException(
                new IllegalArgumentException("No enum constant univ.gov...EStatutDemande.INCONNU"));

        assertThat(response.getBody().message()).isEqualTo("Valeur d'énumération invalide.");
    }

    // ------------------------------------------------------------------
    // handleAccessDeniedException : branches message null / non-null
    // ------------------------------------------------------------------

    @Test
    void handleAccessDeniedException_withMessage_returns403() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleAccessDeniedException(new AccessDeniedException("Role ADMIN requis"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().message()).isEqualTo("Role ADMIN requis");
    }

    @Test
    void handleAccessDeniedException_nullMessage_usesDefaultMessage() {
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleAccessDeniedException(new AccessDeniedException(null));

        assertThat(response.getBody().message()).isEqualTo("Accès non autorisé pour cette opération.");
    }

    // ------------------------------------------------------------------
    // handleGlobalException (catch-all) : branches exposeDetail/isDevMode
    // ------------------------------------------------------------------

    @Test
    void handleGlobalException_devModeExposeDetail_prefixesMessage() {
        setField(handler, "activeProfile", "dev");
        setField(handler, "exposeDetail", true);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleGlobalException(new RuntimeException("panne technique"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().message()).isEqualTo("Erreur: panne technique");
    }

    @Test
    void handleGlobalException_prodModeHideDetail_usesGenericMessage() {
        setField(handler, "activeProfile", "prod");
        setField(handler, "exposeDetail", false);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleGlobalException(new RuntimeException("panne technique"));

        assertThat(response.getBody().message()).isEqualTo("Une erreur interne est survenue.");
    }

    @Test
    void handleGlobalException_nullMessage_usesClassSimpleName() {
        setField(handler, "activeProfile", "dev");
        setField(handler, "exposeDetail", true);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleGlobalException(new RuntimeException());

        assertThat(response.getBody().message()).isEqualTo("Erreur: RuntimeException");
    }

    @Test
    void handleGlobalException_nullActiveProfile_isTreatedAsDevMode() {
        setField(handler, "activeProfile", null);
        setField(handler, "exposeDetail", false);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response =
                handler.handleGlobalException(new RuntimeException("panne"));

        assertThat(response.getBody().message()).isEqualTo("Erreur: panne");
    }

    // ------------------------------------------------------------------
    // handleDataAccessException : mêmes branches exposeDetail/isDevMode
    // ------------------------------------------------------------------

    @Test
    void handleDataAccessException_devMode_includesDetail() {
        setField(handler, "activeProfile", "dev");
        setField(handler, "exposeDetail", false);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler
                .handleDataAccessException(new DataAccessResourceFailureException("connexion perdue"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().message()).contains("connexion perdue");
    }

    @Test
    void handleDataAccessException_prodModeHideDetail_usesGenericMessage() {
        setField(handler, "activeProfile", "prod");
        setField(handler, "exposeDetail", false);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler
                .handleDataAccessException(new DataAccessResourceFailureException("connexion perdue"));

        assertThat(response.getBody().message()).isEqualTo("Erreur d'accès à la base de données.");
    }

    // ------------------------------------------------------------------
    // handleUnexpectedRollbackException : chaîne de causes + fallback
    // ------------------------------------------------------------------

    @Test
    void handleUnexpectedRollbackException_causeIsResourceNotFound_delegatesTo404() {
        UnexpectedRollbackException ex = new UnexpectedRollbackException(
                "rollback", new ResourceNotFoundException("Introuvable"));

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleUnexpectedRollbackException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().message()).isEqualTo("Introuvable");
    }

    @Test
    void handleUnexpectedRollbackException_causeIsDataNotFound_delegatesTo404() {
        UnexpectedRollbackException ex = new UnexpectedRollbackException(
                "rollback", new DataNotFoundException("Absent", "d", 404, LocalDateTime.now()));

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleUnexpectedRollbackException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void handleUnexpectedRollbackException_causeIsBadRequest_delegatesTo400() {
        UnexpectedRollbackException ex = new UnexpectedRollbackException(
                "rollback", new BadRequestException("invalide"));

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleUnexpectedRollbackException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void handleUnexpectedRollbackException_causeIsDataIntegrityViolation_delegatesTo409() {
        UnexpectedRollbackException ex = new UnexpectedRollbackException(
                "rollback", new DataIntegrityViolationException("contrainte"));

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleUnexpectedRollbackException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void handleUnexpectedRollbackException_noKnownCause_usesRootCauseFallback() {
        setField(handler, "activeProfile", "dev");
        setField(handler, "exposeDetail", true);
        UnexpectedRollbackException ex = new UnexpectedRollbackException(
                "rollback", new IllegalStateException("cause profonde"));

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleUnexpectedRollbackException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().message()).contains("cause profonde");
    }

    @Test
    void handleUnexpectedRollbackException_noCauseAtAll_usesExceptionMessage() {
        setField(handler, "activeProfile", "prod");
        setField(handler, "exposeDetail", false);
        UnexpectedRollbackException ex = new UnexpectedRollbackException("rollback sans cause");

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleUnexpectedRollbackException(ex);

        assertThat(response.getBody().message()).isEqualTo("Erreur lors de l'opération.");
    }

    // ------------------------------------------------------------------
    // handleDataIntegrityViolationException : branches resolveIntegrityMessage
    // ------------------------------------------------------------------

    @Test
    void handleDataIntegrityViolationException_duplicateKeyWithMatch_extractsFieldName() {
        Throwable racine = new RuntimeException(
                "duplicate key value violates unique constraint \"promoteur_email_key\"\n"
                        + "  Detail: Key (email)=(test@test.com) already exists.");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("insertion refusee", racine);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataIntegrityViolationException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().message())
                .isEqualTo("Une valeur dupliquée existe déjà pour le champ 'email'.");
    }

    @Test
    void handleDataIntegrityViolationException_uniqueWithoutKeyPattern_usesGenericFieldName() {
        Throwable racine = new RuntimeException("unique constraint violated without key detail");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("insertion refusee", racine);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataIntegrityViolationException(ex);

        assertThat(response.getBody().message())
                .isEqualTo("Une valeur dupliquée existe déjà pour le champ 'indiqué'.");
    }

    @Test
    void handleDataIntegrityViolationException_foreignKey_returnsReferenceMessage() {
        Throwable racine = new RuntimeException("violates foreign key constraint");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("insertion refusee", racine);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataIntegrityViolationException(ex);

        assertThat(response.getBody().message()).contains("référence invalide");
    }

    @Test
    void handleDataIntegrityViolationException_nullValueWithColumnMatch_extractsColumnName() {
        Throwable racine = new RuntimeException(
                "null value in column \"nom_promoteur\" violates not-null constraint");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("insertion refusee", racine);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataIntegrityViolationException(ex);

        assertThat(response.getBody().message()).isEqualTo("Le champ 'nom_promoteur' est obligatoire.");
    }

    @Test
    void handleDataIntegrityViolationException_notNullConstraintWithoutColumnMatch_usesGenericMessage() {
        Throwable racine = new RuntimeException("not-null constraint failed without column detail");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("insertion refusee", racine);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataIntegrityViolationException(ex);

        assertThat(response.getBody().message()).isEqualTo("Un champ obligatoire est manquant.");
    }

    @Test
    void handleDataIntegrityViolationException_unknownCause_returnsGenericConstraintMessage() {
        Throwable racine = new RuntimeException("contrainte inconnue");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("insertion refusee", racine);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataIntegrityViolationException(ex);

        assertThat(response.getBody().message()).isEqualTo("Violation de contrainte de données.");
    }

    @Test
    void handleDataIntegrityViolationException_nullRootCauseMessage_returnsGenericConstraintMessage() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException(null);

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleDataIntegrityViolationException(ex);

        assertThat(response.getBody().message()).isEqualTo("Violation de contrainte de données.");
    }

    // ------------------------------------------------------------------
    // handleHttpMessageNotReadableException : branches buildJsonParsingMessage
    // ------------------------------------------------------------------

    private MockHttpInputMessage inputMessage() {
        return new MockHttpInputMessage(new byte[0]);
    }

    @Test
    void handleHttpMessageNotReadableException_invalidFormatLocalDateTime_returnsSpecificMessage() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        InvalidFormatException cause = InvalidFormatException.from(parser, "format invalide", "abc", LocalDateTime.class);
        cause.prependPath(Object.class, "dateSoumission");
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message())
                .contains("dateSoumission")
                .contains("yyyy-MM-ddTHH:mm:ss");
    }

    @Test
    void handleHttpMessageNotReadableException_invalidFormatLocalDate_returnsSpecificMessage() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        InvalidFormatException cause = InvalidFormatException.from(parser, "format invalide", "abc", LocalDate.class);
        cause.prependPath(Object.class, "dateCreation");
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).contains("dateCreation").contains("yyyy-MM-dd");
    }

    @Test
    void handleHttpMessageNotReadableException_invalidFormatEnum_returnsSpecificMessage() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        InvalidFormatException cause = InvalidFormatException.from(parser, "enum invalide", "INCONNU", ERole.class);
        cause.prependPath(Object.class, "role");
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).contains("role").contains("énumération invalide");
    }

    @Test
    void handleHttpMessageNotReadableException_invalidFormatOtherType_returnsDefaultMessage() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        InvalidFormatException cause = InvalidFormatException.from(parser, "format invalide", "abc", Integer.class);
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).isEqualTo("Erreur de format dans les données JSON");
    }

    @Test
    void handleHttpMessageNotReadableException_invalidFormatNullTargetType_returnsDefaultMessage() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        InvalidFormatException cause = InvalidFormatException.from(parser, "format invalide", "abc", null);
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).isEqualTo("Erreur de format dans les données JSON");
    }

    @Test
    void handleHttpMessageNotReadableException_mismatchedInputWithPath_returnsFieldMessage() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        MismatchedInputException cause = MismatchedInputException.from(parser, String.class, "type incompatible");
        cause.prependPath(Object.class, "libelle");
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).isEqualTo("Erreur de format pour le champ 'libelle'.");
    }

    @Test
    void handleHttpMessageNotReadableException_mismatchedInputWithoutPath_usesDefaultFieldName() throws Exception {
        JsonParser parser = mock(JsonParser.class);
        MismatchedInputException cause = MismatchedInputException.from(parser, String.class, "type incompatible");
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).isEqualTo("Erreur de format pour le champ 'non spécifié'.");
    }

    @Test
    void handleHttpMessageNotReadableException_dateTimeParseException_returnsIndexMessage() {
        DateTimeParseException cause = new DateTimeParseException("date invalide", "2026-13-40", 5);
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error", cause, inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).isEqualTo("Erreur de parsing date/heure à l'index 5");
    }

    @Test
    void handleHttpMessageNotReadableException_unknownRootCause_returnsDefaultMessage() {
        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("parse error sans cause", inputMessage());

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = handler.handleHttpMessageNotReadableException(ex);

        assertThat(response.getBody().message()).isEqualTo("Erreur de format dans les données JSON");
    }
}
