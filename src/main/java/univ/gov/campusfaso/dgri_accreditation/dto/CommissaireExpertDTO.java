package univ.gov.campusfaso.dgri_accreditation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

/**
 * Data Transfer Object pour CommissaireExpert.
 * Utilisé pour transférer les données entre la couche contrôleur et les services.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommissaireExpertDTO {

    /**
     * Identifiant unique du commissaire (référence vers User.id).
     */
    @NotNull(message = "L'identifiant utilisateur est obligatoire")
    @JsonProperty("id")
    private Long id;

    /**
     * Domaine d'expertise du commissaire.
     */
    @NotBlank(message = "La spécialité est obligatoire")
    @JsonProperty("specialite")
    private String specialite;

    /**
     * Diplômes et qualifications.
     */
    @JsonProperty("diplomes")
    private String diplomes;

    /**
     * Nombre d'années d'expérience.
     */
    @PositiveOrZero(message = "L'expérience doit être positive ou nulle")
    @JsonProperty("experienceAnnees")
    private Integer experienceAnnees;

    /**
     * Statut d'activité (true = actif, false = inactif).
     */
    @NotNull(message = "Le statut actif est obligatoire")
    @JsonProperty("actif")
    private Boolean actif;

    /**
     * Date de création.
     */
    @JsonProperty("createdDate")
    private LocalDate createdDate;

    /**
     * Date de dernière modification.
     */
    @JsonProperty("lastModifiedDate")
    private LocalDate lastModifiedDate;

    /**
     * Informations de l'utilisateur associé (optionnel).
     */
    @JsonProperty("user")
    private UserDTO user;
}
