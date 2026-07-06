package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutEtablissement;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutJuridique;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EtablissementDTO {
	
	private Long idEtablissement;
	private String nomEtablissement;
	private String sigle;
	private EStatutJuridique statutJuridique;
	private String region;
	private String province;
	private String commune;
	private String adresseEtablissement;
	private String telephoneEtablissement;
	private String fax;
	private String siteWeb;
	private String emailEtablissement;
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
