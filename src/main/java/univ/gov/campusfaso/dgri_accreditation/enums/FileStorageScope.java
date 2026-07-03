package univ.gov.campusfaso.dgri_accreditation.enums;

/**
 * Périmètres de stockage des fichiers DGRI Accreditations.
 */
public enum FileStorageScope {

    CANDIDATURE("candidatures"),
    DOCUMENTS("documents"),
    PIECES("pieces");

    private final String segment;

    FileStorageScope(String segment) {
        this.segment = segment;
    }

    public String segment() {
        return segment;
    }
}
