package univ.gov.campusfaso.accreditations_service.security.services;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import univ.gov.campusfaso.accreditations_service.dao.entity.User;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Adapter Spring Security : transforme notre entité {@link User}
 * en {@link UserDetails} utilisable par les filtres d'authentification.
 *
 * Note : avec Keycloak en place, cette classe ne sert plus que pour
 * l'authentification locale historique. Sera réduite à l'étape 4.
 */
public class MyUserDetailsImpl implements UserDetails {

    private final Long id;
    private final String nom;
    private final String prenom;
    private final String userName;
    private final String password;
    private final boolean active;
    /** Identifiant du promoteur associé (null si l'utilisateur n'est pas un promoteur). */
    private final Long idPromoteur;
    private final List<GrantedAuthority> authorities;

    public MyUserDetailsImpl(User user) {
        this.id = user.getId();
        this.nom = user.getNom();
        this.prenom = user.getPrenom();
        this.userName = user.getUsername();
        this.password = user.getPassword();
        this.active = user.isActive();
        // Anciennement laissé à null par un commentaire mort : on relie maintenant
        // l'utilisateur à son promoteur s'il en a un.
        this.idPromoteur = user.getPromoteur() == null ? null : user.getPromoteur().getIdPromoteur();
        // Un seul rôle par utilisateur dans le modèle actuel (champ String).
        this.authorities = Collections.singletonList(new SimpleGrantedAuthority(user.getRole()));
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }

    public Long getIdPromoteur() {
        return idPromoteur;
    }
}
