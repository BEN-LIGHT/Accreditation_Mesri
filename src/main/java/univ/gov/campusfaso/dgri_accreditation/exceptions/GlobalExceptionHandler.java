package univ.gov.campusfaso.dgri_accreditation.exceptions;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import univ.gov.campusfaso.dgri_accreditation.security.exception.AccessDeniedException;

import com.fasterxml.jackson.databind.JsonMappingException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestControllerAdvice
@Order(1)
@Slf4j
public class GlobalExceptionHandler {

    private static final String PACKAGE_PREFIX = "univ.gov.campusfaso.dgri_accreditation";

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Value("${api.errors.expose-detail:true}")
    private boolean exposeDetail;

    private ErrorDetails extractErrorDetails(Throwable ex) {
        String message = safeMessage(ex);
        StackTraceElement element = findRelevantStackTraceElement(ex.getStackTrace());
        if (element == null) {
            return new ErrorDetails(message, "N/A", -1, ex.getClass().getName(), "N/A");
        }
        return new ErrorDetails(
                message,
                element.getFileName(),
                element.getLineNumber(),
                element.getClassName(),
                element.getMethodName()
        );
    }

    private StackTraceElement findRelevantStackTraceElement(StackTraceElement[] stackTrace) {
        if (stackTrace == null || stackTrace.length == 0) {
            return null;
        }
        for (StackTraceElement element : stackTrace) {
            if (isApplicationFrame(element)) {
                return element;
            }
        }
        return stackTrace[0];
    }

    private boolean isApplicationFrame(StackTraceElement element) {
        return element.getClassName() != null && element.getClassName().startsWith(PACKAGE_PREFIX);
    }

    private String safeMessage(Throwable ex) {
        return ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
    }

    private boolean isDevMode() {
        return activeProfile == null
                || activeProfile.contains("dev")
                || activeProfile.contains("local")
                || activeProfile.contains("test");
    }

    @ExceptionHandler({ NoResourceFoundException.class, NoHandlerFoundException.class })
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(Exception ex) {
        log.warn("Endpoint non trouvé: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "L'endpoint demandé n'existe pas : " + ex.getMessage(),
                LocalDateTime.now(),
                new ErrorDetails(ex.getMessage(), "N/A", -1, ex.getClass().getName(), "N/A")
        ));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage() != null ? ex.getMessage() : "Ressource non trouvée",
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDataNotFoundException(DataNotFoundException ex) {
        log.warn("Data not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage() != null ? ex.getMessage() : "Données non trouvées",
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                LocalDateTime.now()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            errors.put(fieldName, error.getDefaultMessage());
        });
        Map<String, Object> body = new HashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("message", "Erreur de validation");
        body.put("timestamp", LocalDateTime.now());
        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        log.warn("JSON parsing error: {}", ex.getMessage());
        String userMessage = buildJsonParsingMessage(ex);
        return ResponseEntity.badRequest().body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                userMessage,
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        log.error("Data integrity violation: {}", ex.getMessage(), ex);
        String rootCauseMessage = NestedExceptionUtils.getMostSpecificCause(ex).getMessage();
        String userMessage = resolveIntegrityMessage(rootCauseMessage, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                userMessage,
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLockingFailureException(OptimisticLockingFailureException ex) {
        log.warn("Optimistic locking failure: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "La ressource a été modifiée par un autre utilisateur. Veuillez réessayer.",
                LocalDateTime.now()
        ));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccessException(DataAccessException ex) {
        log.error("Data access error: {}", ex.getMessage(), ex);
        String message = exposeDetail || isDevMode()
                ? "Erreur d'accès à la base de données: " + ex.getMessage()
                : "Erreur d'accès à la base de données.";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                message,
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Les données fournies ne respectent pas les contraintes de validation.",
                LocalDateTime.now()
        ));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex) {
        log.warn("Entity not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage() != null ? ex.getMessage() : "Entité non trouvée",
                LocalDateTime.now()
        ));
    }

    @ExceptionHandler(UnexpectedRollbackException.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedRollbackException(UnexpectedRollbackException ex) {
        log.error("Unexpected rollback: {}", ex.getMessage(), ex);
        Throwable current = ex;
        while (current != null) {
            if (current instanceof ResourceNotFoundException rnfe) {
                return handleResourceNotFoundException(rnfe);
            }
            if (current instanceof DataNotFoundException dnfe) {
                return handleDataNotFoundException(dnfe);
            }
            if (current instanceof BadRequestException bre) {
                return handleBadRequestException(bre);
            }
            if (current instanceof DataIntegrityViolationException dive) {
                return handleDataIntegrityViolationException(dive);
            }
            current = current.getCause();
        }
        Throwable rootCause = NestedExceptionUtils.getRootCause(ex);
        String causeMessage = rootCause != null ? rootCause.getMessage() : ex.getMessage();
        String message = exposeDetail || isDevMode()
                ? "Erreur lors de l'opération: " + causeMessage
                : "Erreur lors de l'opération.";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                message,
                LocalDateTime.now(),
                extractErrorDetails(rootCause != null ? rootCause : ex)
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        String message = ex.getMessage() != null ? ex.getMessage() : "Argument invalide";
        if (message.contains("No enum constant") || message.contains("enum")) {
            message = "Valeur d'énumération invalide.";
        }
        return ResponseEntity.badRequest().body(new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                message,
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage() != null ? ex.getMessage() : "Accès non autorisé pour cette opération.",
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex) {
        log.error("Internal server error: {}", ex.getMessage(), ex);
        String fullMessage = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        String message = exposeDetail || isDevMode()
                ? "Erreur: " + fullMessage
                : "Une erreur interne est survenue.";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                message,
                LocalDateTime.now(),
                extractErrorDetails(ex)
        ));
    }

    private static final String MESSAGE_FORMAT_JSON_PAR_DEFAUT = "Erreur de format dans les données JSON";

    private String buildJsonParsingMessage(HttpMessageNotReadableException ex) {
        Throwable rootCause = ex.getRootCause();
        if (rootCause instanceof InvalidFormatException formatException) {
            return messageForInvalidFormat(formatException);
        }
        if (rootCause instanceof MismatchedInputException mismatchedException) {
            return messageForMismatchedInput(mismatchedException);
        }
        if (rootCause instanceof DateTimeParseException dateTimeException) {
            return "Erreur de parsing date/heure à l'index " + dateTimeException.getErrorIndex();
        }
        return MESSAGE_FORMAT_JSON_PAR_DEFAUT;
    }

    private String messageForInvalidFormat(InvalidFormatException formatException) {
        String fieldName = firstPathFieldName(formatException.getPath());
        String receivedValue = formatException.getValue() != null ? formatException.getValue().toString() : "";
        Class<?> targetType = formatException.getTargetType();
        if (targetType == null) {
            return MESSAGE_FORMAT_JSON_PAR_DEFAUT;
        }
        if (LocalDateTime.class.isAssignableFrom(targetType)) {
            return String.format("Le champ '%s' doit être au format yyyy-MM-ddTHH:mm:ss. Valeur reçue: '%s'", fieldName, receivedValue);
        }
        if (java.time.LocalDate.class.isAssignableFrom(targetType)) {
            return String.format("Le champ '%s' doit être au format yyyy-MM-dd. Valeur reçue: '%s'", fieldName, receivedValue);
        }
        if (targetType.isEnum()) {
            return String.format("Le champ '%s' contient une valeur d'énumération invalide: '%s'", fieldName, receivedValue);
        }
        return MESSAGE_FORMAT_JSON_PAR_DEFAUT;
    }

    private String messageForMismatchedInput(MismatchedInputException mismatchedException) {
        String fieldName = firstPathFieldName(mismatchedException.getPath());
        return String.format("Erreur de format pour le champ '%s'.", fieldName);
    }

    private String firstPathFieldName(List<JsonMappingException.Reference> path) {
        if (path.isEmpty()) {
            return "non spécifié";
        }
        return path.get(path.size() - 1).getFieldName();
    }

    private String resolveIntegrityMessage(String rootCauseMessage, String fullMessage) {
        if (rootCauseMessage == null) {
            return "Violation de contrainte de données.";
        }
        String lower = rootCauseMessage.toLowerCase();
        if (lower.contains("duplicate") || lower.contains("unique") || (fullMessage != null && fullMessage.toLowerCase().contains("duplicate key"))) {
            Matcher fieldMatcher = Pattern.compile("Key \\(([^\\)]+)\\)", Pattern.CASE_INSENSITIVE).matcher(rootCauseMessage);
            String fieldName = fieldMatcher.find() ? fieldMatcher.group(1) : "indiqué";
            return String.format("Une valeur dupliquée existe déjà pour le champ '%s'.", fieldName);
        }
        if (lower.contains("foreign key")) {
            return "Une référence invalide a été fournie. Vérifiez que toutes les entités référencées existent.";
        }
        if (lower.contains("null value") || lower.contains("not-null constraint")) {
            Matcher nullMatcher = Pattern.compile("null value in column \"([^\"]+)\"", Pattern.CASE_INSENSITIVE).matcher(rootCauseMessage);
            if (nullMatcher.find()) {
                return String.format("Le champ '%s' est obligatoire.", nullMatcher.group(1));
            }
            return "Un champ obligatoire est manquant.";
        }
        return "Violation de contrainte de données.";
    }

    public record ErrorResponse(
            int status,
            String message,
            LocalDateTime timestamp,
            ErrorDetails details
    ) {
        public ErrorResponse(int status, String message, LocalDateTime timestamp) {
            this(status, message, timestamp, null);
        }
    }

    public record ErrorDetails(
            String errorMessage,
            String fileName,
            int lineNumber,
            String className,
            String methodName
    ) {
    }
}
