package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.Promoteur;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.ERole;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
public class UserDTO {
    /**
     * identifiant.
     */
    @EqualsAndHashCode.Include
    private Long id;
    /**
     * nom.
     */
    private String nom;
    /**
     * prenom.
     */
    private String prenom;
    private String userName;
    /**
     * nom utilisatuer.
     */
    private String password;
    /**
     * statut d'activatiion.
     */
    private boolean active;
    /**
     * adresse email.
     */
    private String email;
    /**
     * role.
     */
    @Enumerated(EnumType.STRING)
    private ERole role;
    /**
     * abject du promoteur
     */
    private PromoteurDTO promoteur;
}
