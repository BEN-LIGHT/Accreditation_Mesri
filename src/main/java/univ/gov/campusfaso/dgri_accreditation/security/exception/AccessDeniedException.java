package univ.gov.campusfaso.dgri_accreditation.security.exception;

public class AccessDeniedException extends RuntimeException {

    private final String[] requiredRoles;
    private final String[] userRoles;

    public AccessDeniedException(String message) {
        super(message);
        this.requiredRoles = new String[0];
        this.userRoles = new String[0];
    }

    public AccessDeniedException(String message, String[] requiredRoles) {
        super(message);
        this.requiredRoles = requiredRoles != null ? requiredRoles : new String[0];
        this.userRoles = new String[0];
    }

    public AccessDeniedException(String message, String[] requiredRoles, String[] userRoles) {
        super(message);
        this.requiredRoles = requiredRoles != null ? requiredRoles : new String[0];
        this.userRoles = userRoles != null ? userRoles : new String[0];
    }

    public String[] getRequiredRoles() {
        return requiredRoles;
    }

    public String[] getUserRoles() {
        return userRoles;
    }
}
