package univ.gov.campusfaso.dgri_accreditation.config;

/**
 * Constantes pour les endpoints de l'API DGRI Accreditations.
 */
public final class ApiEndpoints {

    private ApiEndpoints() {
    }

    public static final String API_BASE = "/api/v1";

    public static final String HEALTH = API_BASE + "/health";

    public static final String AUTH = API_BASE + "/auth";

    public static final String CURRENT_USER = API_BASE + "/me";

    public static final String ADMIN_USERS = API_BASE + "/admin/users";

    public static final String AUDIT_LOGS = API_BASE + "/audit-logs";

    public static final String AUDIT_LOGS_ID = AUDIT_LOGS + "/{id}";

    public static final String FILES = API_BASE + "/files";
}
