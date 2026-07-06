package univ.gov.campusfaso.accreditations_service.exception;

import com.github.dozermapper.core.MappingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Collections;
import java.util.Map;

@RestControllerAdvice
public class CustomExceptionHandler {

	/** Corps JSON uniforme {"message": "..."} attendu par le frontend (e.response.data.message). */
	private static Map<String, String> corps(String message) {
		return Collections.singletonMap("message", message);
	}

	/**
	 * RG-04 : action refusée car les frais d'analyse ne sont pas réglés.
	 * 402 Payment Required est le statut HTTP sémantiquement adapté.
	 */
	@ExceptionHandler(PaiementRequisException.class)
	public ResponseEntity<Map<String, String>> handlePaiementRequis(PaiementRequisException e) {
		return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(corps(e.getMessage()));
	}

	/**
	 * Transition de statut non autorisée par la state machine du workflow.
	 * 409 Conflict : l'état courant de la ressource interdit l'action.
	 */
	@ExceptionHandler(TransitionInterditeException.class)
	public ResponseEntity<Map<String, String>> handleTransitionInterdite(TransitionInterditeException e) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(corps(e.getMessage()));
	}

	/**
	 * RG-03 : critères d'éligibilité obligatoires non satisfaits à la soumission.
	 * 422 Unprocessable Entity : la requête est bien formée mais ne respecte pas
	 * les règles métier. On renvoie aussi la liste des critères concernés.
	 */
	@ExceptionHandler(CritereNonSatisfaitException.class)
	public ResponseEntity<Map<String, Object>> handleCritereNonSatisfait(CritereNonSatisfaitException e) {
		Map<String, Object> body = new java.util.LinkedHashMap<>();
		body.put("message", e.getMessage());
		body.put("criteresManquants", e.getCriteresManquants());
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
	}

	/**
	 * RG-07 : tentative d'accréditation sans procès-verbal de délibération.
	 * 422 Unprocessable Entity : précondition métier non remplie.
	 */
	@ExceptionHandler(PvRequisException.class)
	public ResponseEntity<Map<String, String>> handlePvRequis(PvRequisException e) {
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(corps(e.getMessage()));
	}

	/**
	 * Aucune session d'accréditation OUVERTE pour accueillir un nouveau dépôt.
	 * 422 Unprocessable Entity : précondition métier non remplie.
	 */
	@ExceptionHandler(SessionIndisponibleException.class)
	public ResponseEntity<Map<String, String>> handleSessionIndisponible(SessionIndisponibleException e) {
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(corps(e.getMessage()));
	}

	/**
	 * Un commissaire tente d'évaluer un dossier déjà traité (par un autre
	 * commissaire, ou par le chemin agent existant). 409 Conflict.
	 */
	@ExceptionHandler(DossierDejaTraiteException.class)
	public ResponseEntity<Map<String, String>> handleDossierDejaTraite(DossierDejaTraiteException e) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(corps(e.getMessage()));
	}

	@ExceptionHandler(FileNotSupportedException.class)
	public ResponseEntity<String> handleFileNotSupportedException(FileNotSupportedException e) {
		return ResponseEntity.badRequest().body("Erreur : " + e.getMessage());
	}
	
	@ExceptionHandler(DtoNullException.class)
	public ResponseEntity<String> handleDtoNullException(DtoNullException e) {
		return ResponseEntity.badRequest().body("Erreur : " + e.getMessage());
	}
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<String> handleResourceNotFoundException(ResourceNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Erreur : " + e.getMessage());
	}
	
	@ExceptionHandler(MappingException.class)
	public ResponseEntity<String> handleMappingException(MappingException e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur : " + e.getMessage());
	}
}
