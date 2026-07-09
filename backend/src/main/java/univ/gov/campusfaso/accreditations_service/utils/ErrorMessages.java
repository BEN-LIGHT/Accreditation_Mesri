package univ.gov.campusfaso.accreditations_service.utils;

public final class ErrorMessages {
	
	// Constantes pour les messages d'erreur
	public static final String FILE_NOT_SUPPORTED = "Type de fichier non supporté: type .%s, %s";
	public static final String RESOURCE_NOT_FOUND = "%s non trouvé avec l'ID: %d";
	public static final String DTO_NULL = "L'object ne doit pas pas être null";
	
	
	// Constructeur privé pour empêcher l'instanciation
	private ErrorMessages() {
		throw new UnsupportedOperationException("Cette classe ne peut pas être instanciée");
	}
	
	// Méthodes utilitaires (si nécessaire)
	public static String getFileNotSupportedMessage(String fileType, String filename) {
		return String.format(FILE_NOT_SUPPORTED, filename, fileType);
	}
	
	public static String getResourceNotFoundMessage(String ressource, Long id) {
		return String.format(RESOURCE_NOT_FOUND, ressource, id);
	}
	
	public static String getDtoNullMessage() {
		return String.format(DTO_NULL);
	}
}

