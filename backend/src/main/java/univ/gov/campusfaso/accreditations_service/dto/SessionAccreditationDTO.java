package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EEtatSession;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SessionAccreditationDTO {
	private Long idSession;
	private String libelleSession;
	private String descriptionSession;
	private LocalDate dateOuverture;
	private LocalDate dateFermeture;
	private String dateOuvertureString;
	private String dateFermetureString;
	private AnneeDTO annee;
	/** OUVERT tant que la session accepte de nouveaux dépôts, FERME sinon. */
	private EEtatSession etatSession;
	private TypeSessionDTO typeSession;
	/** Types de demande couverts (informatif uniquement, aucun dépôt n'est bloqué). */
	private List<TypeDemandeDTO> typesDemandeCouverts;

}
