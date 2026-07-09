package univ.gov.campusfaso.accreditations_service.dto;


import lombok.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;

import java.time.Instant;
import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DemandeAccreditationDTO {
	
	private Long idDemandeAccreditation;
	private String libelleDemande;
	private Instant dateSoumission;
	private String dateSoumissionString;
	private EStatutDemande statutDemande;
	private EAvis avis;
	// Champs présents sur l'entité ET attendus par le front, mais oubliés
	// dans le DTO : sans eux, Dozer ne les mappe pas et le JSON renvoie null.
	private String numeroAccreditation;   // débloque "Renouveler" + "Arrêté PDF"
	private LocalDate dateDecision;
	private LocalDate dateValidite;
	private LocalDate dateExpiration;
	private String motifComplements;      // motif affiché au promoteur (compléments)
	private String motifRejet;            // motif affiché au promoteur (rejet)
	private SessionAccreditationDTO sessionAccreditation;
	private TypeDemandeDTO typeDemande;
	private PromoteurDTO promoteur;
	private EtablissementDTO etablissement;
	private boolean paiementValide;

}

