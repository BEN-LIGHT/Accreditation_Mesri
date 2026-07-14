package univ.gov.campusfaso.dgri_accreditation.config;

public final class EndpointConfig {

    private EndpointConfig() {
    }

	public static final String URI_PREFIX = "/dgri-accreditations";
	public static final String ANNEE = "/annees";
	public static final String DEMANDE_ACCREDITATION = "/demande-accreditations";
	public static final String DOCUMENT = "/documents";
	public static final String DOSSIER_SUIVI = "/dossier-suivis";
	public static final String ETABLISSEMENT = "/etablissements";
	public static final String HELLO = "/hello";
	public static final String INE_URI_SECURE = "/dgri-auth";
	public static final String NOTIFICATION = "/notifications";
	public static final String PIECE_JOINTE_OBLIGATOIRE = "/piece-jointe_obligatoires";
	public static final String PROMOTEUR = "/promoteurs";
	public static final String RESPONSABLE_ETABLISSEMENT = "/responsable-etablissement";
	public static final String SESSION_ACCREDIDATION = "/session-accreditation";
	public static final String TYPE_DEMANDE = "/type-demandes";
	public static final String TYPE_DOCUMENT = "/type-documents";
	public static final String TYPE_ETABLISSEMENT = "/type-etablissements";
	public static final String TYPE_NOTIFICATION = "/type-notifications";
	public static final String TYPE_PIECE_JOINT = "/type-piece-jointes";
	public static final String TYPE_RECHERCHE = "/type-recherches";

    public static final String BACKEND_URL = "http://localhost:8083/service/api/dgri";

    // --- Endpoints ajoutés par le workflow ---
    public static final String WORKFLOW_DEMANDES = "/workflow/demandes";
    public static final String PAIEMENTS = "/paiements";
    public static final String REPERTOIRE = "/repertoire";
    public static final String ARRETES = "/arretes";

    // --- Endpoints d'administration paramétrable (CRUD) ---
    public static final String CRITERES_ELIGIBILITE = "/criteres-eligibilite";
    public static final String FRAIS_ANALYSE        = "/frais-analyse";

    // --- Tableau de bord (synthèse promoteur / agent) ---
    public static final String TABLEAU_DE_BORD = "/tableau-de-bord";

    // --- Équipes (diagramme : EQUIPE / Type Equipe) ---
    public static final String TYPE_EQUIPE = "/type-equipes";
    public static final String EQUIPE      = "/equipes";

    // --- Champs dynamiques par type de demande ---
    public static final String CHAMPS_DYNAMIQUES = "/champs-dynamiques";

    // --- Sessions : catalogue de types ---
    public static final String TYPE_SESSION = "/type-sessions";
}
