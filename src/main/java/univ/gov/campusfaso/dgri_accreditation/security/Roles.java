package univ.gov.campusfaso.dgri_accreditation.security;

/**
 * Rôles Keycloak pour le service DGRI Accreditations.
 * Convention : campus-dgri-accreditations-{profil}
 */
public final class Roles {

    private Roles() {
    }

    public static final String ADMIN = "campus-dgri-accreditations-admin";
    public static final String AGENT = "campus-dgri-accreditations-agent";
    public static final String CANDIDAT = "campus-dgri-accreditations-candidat";
    public static final String ETUDIANT = "campus-etudiant";

    public static final String[] ADMIN_ROLES = { ADMIN };
    public static final String[] AGENT_ROLES = { ADMIN, AGENT };
    public static final String[] CANDIDAT_ROLES = { CANDIDAT, ETUDIANT };
    public static final String[] ALL_ROLES = { ADMIN, AGENT, CANDIDAT, ETUDIANT };
}
