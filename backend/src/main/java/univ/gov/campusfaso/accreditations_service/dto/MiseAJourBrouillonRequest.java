package univ.gov.campusfaso.accreditations_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Corps de la requête PUT /workflow/demandes/{id}/brouillon.
 * Tous les champs sont optionnels : seuls les non-null sont appliqués.
 * Couvre les étapes 1 (Promoteur), 2 (Demande) et 3 (Établissement).
 */
@Data
@NoArgsConstructor
public class MiseAJourBrouillonRequest {

    // --- Étape 1 : Promoteur ---
    private String nomPromoteur;
    private String prenomPromoteur;
    private String emailPromoteur;
    private String telephonePromoteur;
    private String gradePromoteur;
    private Boolean national;
    private String typePromoteur; // "PHYSIQUE" | "MORALE"

    // --- Étape 2 : Demande ---
    private Long idTypeDemande;
    private String intituleProjet; // → libelleDemande sur l'entité

    // --- Étape 3 : Établissement ---
    private String nomEtablissement;
    private String sigle;
    private String statutJuridique;       // "SARL" | "SA" | "EURL"
    private String region;
    private String province;
    private String commune;
    private String adresseEtablissement;
    private String telephoneEtablissement;
    private String emailEtablissement;
    private String siteWeb;
    private LocalDate dateCreation;
    private Long idTypeEtablissement;
    private Long idTypeRecherche;
}
