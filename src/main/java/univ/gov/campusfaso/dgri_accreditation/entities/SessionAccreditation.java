package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.dgri_accreditation.enums.EEtatSession;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "session_accreditation")
public class SessionAccreditation extends AbstractAuditingEntity {
	@OneToMany(mappedBy = "sessionAccreditation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<DemandeAccreditation> demandeAccreditations;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_session")
	private Long idSession;
	@Column(name = "libelle_session")
	private String libelleSession;
	@Column(name = "description_session")
	private String descriptionSession;
	@Column(name = "date_ouverture")
	private LocalDate dateOuverture;
	@Column(name = "date_fermeture")
	private LocalDate dateFermeture;
	// FK vers l'année administrative (snake_case ASCII pour compatibilité Postgres/H2).
	@ManyToOne(optional = false)
	@JoinColumn(name = "id_annee")
	private Annee annee;
	@Enumerated(EnumType.STRING)
	private EEtatSession etatSession;

	/** Type de session (diagramme : "type session"), optionnel. */
	@ManyToOne
	@JoinColumn(name = "id_type_session")
	private TypeSession typeSession;

	/**
	 * Types de demande couverts par cette session (lien purement informatif :
	 * n'empêche aucun dépôt, sert juste à afficher "cette session concerne
	 * ces types de dossiers" côté admin/promoteur/agent/commissaire).
	 */
	@ManyToMany
	@JoinTable(name = "session_type_demande",
			joinColumns = @JoinColumn(name = "id_session"),
			inverseJoinColumns = @JoinColumn(name = "id_type_demande"))
	private List<TypeDemande> typesDemandeCouverts = new ArrayList<>();

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof SessionAccreditation that)) return false;
		return idSession != null && Objects.equals(idSession, that.idSession);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
