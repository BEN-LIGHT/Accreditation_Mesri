package univ.gov.campusfaso.dgri_accreditation.dto;

import lombok.*;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutEtablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutJuridique;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EtablissementDTO {

	private Long idEtablissement;

	@NotBlank(message = "Le nom de l'établissement est obligatoire")
	private String nomEtablissement;

	private String sigle;

	@NotNull(message = "Le statut juridique est obligatoire")
	private EStatutJuridique statutJuridique;

	@NotBlank(message = "La région est obligatoire")
	private String region;

	@NotBlank(message = "La province est obligatoire")
	private String province;

	@NotBlank(message = "La commune est obligatoire")
	private String commune;

	private String adresseEtablissement;

	@NotBlank(message = "Le téléphone de l'établissement est obligatoire")
	private String telephoneEtablissement;

	private String fax;
	private String siteWeb;

	@NotBlank(message = "L'email de l'établissement est obligatoire")
	@Email(message = "L'email de l'établissement n'est pas valide")
	private String emailEtablissement;

	@NotNull(message = "La date de création est obligatoire")
	private LocalDate dateCreation;
	private String dateCreationString;
	private String lienArreteCreation;
	private EStatutEtablissement statutEtablissement;
	/**
	 * Boolean (et non boolean primitif) : permet de distinguer "non fourni
	 * par l'appelant" (null) de "explicitement à false", pour ne pas écraser
	 * silencieusement la valeur par défaut (true) à la création.
	 */
	private Boolean estActif;
	private PromoteurDTO promoteur;
	private TypeEtablissementDTO typeEtablissement;
	private TypeRechercheDTO typeRecherche;
	
}
