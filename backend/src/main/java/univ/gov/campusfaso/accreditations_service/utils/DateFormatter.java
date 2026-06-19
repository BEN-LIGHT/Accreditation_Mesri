package univ.gov.campusfaso.accreditations_service.utils;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
public class DateFormatter {
	private static final String DEFAULT_FORMAT = "dd-MM-yyyy";
	
	//formateur de instantDate en string
	public String getInstantDateString(Instant date) {
		if (date == null) {
			return null;
		}
		// Créer un formatteur pour le format désiré
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
											  .withZone(ZoneId.systemDefault()); // Assurez-vous d'utiliser une zone temporelle
		// Formater la date
		return formatter.format(date);
	}
	
	
	public String getLocalDateString(LocalDate date) {
		if (date == null) {
			return null;
		}
		// Créer un formatteur pour le format désiré
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		// Formater la date
		return date.format(formatter);
	}
}
