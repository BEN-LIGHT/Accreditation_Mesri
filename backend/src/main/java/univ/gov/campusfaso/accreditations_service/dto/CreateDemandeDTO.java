package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutEtablissement;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutJuridique;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CreateDemandeDTO {
	
	// les id des types
	private Long idTypeDemandeAccreditation;
	private Long idTypeRecherche;
	private Long idTypeEtablissement;
	
	//les champs DTO pour le promoteur
	private String nomPromoteur;
	private String prenomPromoteur;
	private String gradePromoteur;
	private String telephone;
	private String email;
	private String adresse;
	private String typePromoteur;
	
	/*les champs pour la demande
	 *pas besoin de promoteurDTO, typeDemandeDTO et
	 * etablissementDTO car on ira les chercher dans la bd
	 * */
	private String libelleDemande;
	private EStatutDemande statutDemande;
	
	//les champs pour etablissement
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
	private String lienArreteCreation;
	private EStatutEtablissement statutEtablissement;
	
	private List<DocumentDTO> documentDTOS;
}
