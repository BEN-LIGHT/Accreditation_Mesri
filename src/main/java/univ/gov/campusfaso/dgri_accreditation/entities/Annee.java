package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "annee")
public class Annee extends AbstractAuditingEntity {
	
	@OneToMany(mappedBy = "annee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<SessionAccreditation> sessionAccreditations;
	@OneToMany(mappedBy = "annee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<DossierSuivi> dossierSuivis;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_annee")
	private Long idAnnee;
	@Column(name = "libelle_annee")
	private String libelleAnnee;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Annee that)) return false;
		return idAnnee != null && Objects.equals(idAnnee, that.idAnnee);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
