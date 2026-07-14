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
@Table(name = "dossier_suivi")
public class DossierSuivi extends AbstractAuditingEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_dossier_suivi")
	private Long idDossierSuivi;
	
	@Column(name = "libelle_dossier_suivi")
	private String libelleDossierSuivi;
	
	// Typo corrigée (anciennement "desciption_dossier_suivi").
	@Column(name = "description_dossier_suivi")
	private String descriptionDossierSuivi;

	@ManyToOne(optional = false)
	@JoinColumn(name = "id_annee")
	private Annee annee;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "id_etablissement")
	private Etablissement etablissement;
	
	@OneToMany(mappedBy = "dossierSuivi", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Document> documents;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof DossierSuivi that)) return false;
		return idDossierSuivi != null && Objects.equals(idDossierSuivi, that.idDossierSuivi);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
