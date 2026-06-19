package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "annee")
public class Annee extends AbstractAuditingEntity {
	
	@OneToMany(mappedBy = "annee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	List<SessionAccreditation> sessionAccreditations;
	@OneToMany(mappedBy = "annee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	List<DossierSuivi> dossierSuivis;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_annee")
	private Long idAnnee;
	@Column(name = "libelle_annee")
	private String libelleAnnee;
	
}
