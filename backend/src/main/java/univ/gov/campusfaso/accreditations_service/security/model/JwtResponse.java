package univ.gov.campusfaso.accreditations_service.security.model;

import java.util.List;

/**
 * Réponse renvoyée au client après une authentification réussie.
 * Contient le jeton d'accès et les informations utiles pour identifier
 * le promoteur connecté côté frontend.
 */
public class JwtResponse {
    private String token;
    private final String type = "Bearer";
    private Long id;
    private String username;
    private String nom;
    private String prenom;
    /** Identifiant du promoteur associé (null si l'utilisateur n'est pas un promoteur). */
    private Long idPromoteur;
    private String email;
    private List<String> roles;

    public JwtResponse() {
    }

    public JwtResponse(String accessToken, Long id, String username, String nom, String prenom,
                       Long idPromoteur, String email, List<String> roles) {
        this.token = accessToken;
        this.id = id;
        this.username = username;
        this.nom = nom;
        this.prenom = prenom;
        this.idPromoteur = idPromoteur;
        this.email = email;
        this.roles = roles;
    }

    public String getAccessToken() {
        return token;
    }

    public void setAccessToken(String accessToken) {
        this.token = accessToken;
    }

    public String getTokenType() {
        return type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Long getIdPromoteur() {
        return idPromoteur;
    }

    public List<String> getRoles() {
        return roles;
    }
}
