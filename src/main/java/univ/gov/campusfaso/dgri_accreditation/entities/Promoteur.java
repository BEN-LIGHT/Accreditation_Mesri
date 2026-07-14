package univ.gov.campusfaso.dgri_accreditation.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.dgri_accreditation.enums.ETypePromoteur;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "promoteur")
public class Promoteur extends AbstractAuditingEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_promoteur")
	private Long idPromoteur;
	
	@Column(name = "nom_promoteur", nullable = false)
	private String nomPromoteur;
	
	@Column(name = "prenom_promoteur", nullable = false)
	@NotBlank(message = "Le nom du promoteur ne peut pas être vide.")
	private String prenomPromoteur;
	
	@Column(name = "telephone")
	private String telephone;
	
	// Grade ou titre académique du promoteur (Pr, Dr, etc.).
	@Column(name = "grade_promoteur")
	private String gradePromoteur;
	
	@Column(name = "national")
	private boolean national;
	
	@Column(name = "email", nullable = false, unique = true)
	private String email;
	
	@Column(name = "adresse")
	private String adresse;
	
	@OneToOne(mappedBy = "promoteur")
	private User user;
	
	@OneToMany(mappedBy = "promoteur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonIgnore
	private List<DemandeAccreditation> demandeAccreditations;
	
	@OneToMany(mappedBy = "promoteur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Etablissement> etablissements;

	@OneToMany(mappedBy = "promoteur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonIgnore
	private List<Equipe> equipes;

	@Enumerated(EnumType.STRING)
	@Column(name = "type_promoteur")
	private ETypePromoteur typePromoteur;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Promoteur that)) return false;
		return idPromoteur != null && Objects.equals(idPromoteur, that.idPromoteur);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}