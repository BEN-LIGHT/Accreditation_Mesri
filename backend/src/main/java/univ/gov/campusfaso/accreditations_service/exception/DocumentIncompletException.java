package univ.gov.campusfaso.accreditations_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)

public class DocumentIncompletException extends RuntimeException {
	
	public DocumentIncompletException(String message) {
		super(message);
	}
}