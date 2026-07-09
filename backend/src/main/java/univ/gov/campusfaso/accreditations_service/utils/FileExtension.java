package univ.gov.campusfaso.accreditations_service.utils;

import org.springframework.stereotype.Component;

@Component
public class FileExtension {
	public String getFileExtension(String filename) {
		int lastIndexOfDot = filename.lastIndexOf('.');
		if (lastIndexOfDot == -1 || lastIndexOfDot == filename.length() - 1) {
			return ""; // Pas d'extension
		}
		return filename.substring(lastIndexOfDot + 1).toLowerCase(); // Retourne l'extension en minuscules
	}
}
