package univ.gov.campusfaso.accreditations_service.config.errors;

public class ApiCode {
    /**
     * operation réalisé avec succès.
     */
    public static final int SUCCESS = 200;
    /**
     * operation non authorisé par faute de droit.
     */
    public static final int NOT_AUTHORIZED = 401;
    /**
     * operation interdite.
     */
    public static final int FORBIDDEN = 403;
    /**
     * ressource inaccessible.
     */
    public static final int NOT_FOUND = 404;
}
