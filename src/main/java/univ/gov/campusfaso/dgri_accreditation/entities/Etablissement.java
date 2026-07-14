package univ.gov.campusfaso.dgri_accreditation.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutEtablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutJuridique;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "etablissement")
public class Etablissement extends AbstractAuditingEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_etablissement")
	private Long idEtablissement;
	
	@Column(name = "nom_etablissement", nullable = false)
	@NotBlank(message = "Le nom de l'établissement ne peut pas être vide.")
	private String nomEtablissement;
	
	@Column(name = "sigle")
	private String sigle;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "statut_juridique", nullable = false)
	private EStatutJuridique statutJuridique;
	
	@Column(name = "region", nullable = false)
	private String region;
	
	@Column(name = "province", nullable = false)
	private String province;
	
	@Column(name = "commune", nullable = false)
	private String commune;
	
	@Column(name = "adresse_etablissement")
	private String adresseEtablissement;
	
	@Column(name = "telephone_etablissement", nullable = false)
	private String telephoneEtablissement;
	
	@Column(name = "fax")
	private String fax;
	
	@Column(name = "site_web")
	private String siteWeb;
	
	@Column(name = "email_etablissement", nullable = false, unique = true)
	private String emailEtablissement;
	
	@Column(name = "date_creation", nullable = false)
	private LocalDate dateCreation;
	
	@Column(name = "lien_arrete_creation")
	private String lienArreteCreation;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "statut_etablissement")
	private EStatutEtablissement statutEtablissement;

	@Column(name = "est_actif", nullable = false)
	private boolean estActif = true;

	@ManyToOne(optional = false)
	@JoinColumn(name = "id_promoteur")
	private Promoteur promoteur;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "id_type_etablissement")
	private TypeEtablissement typeEtablissement;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "id_type_recherche")
	private TypeRecherche typeRecherche;
	
	@OneToMany(mappedBy = "etablissement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonIgnore
	private List<DemandeAccreditation> demandeAccreditations;
	
	@OneToMany(mappedBy = "etablissement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<DossierSuivi> dossierSuivis;
	
	@OneToMany(mappedBy = "etablissement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<ResponsableEtablissement> responsableEtablissements;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Etablissement that)) return false;
		return idEtablissement != null && Objects.equals(idEtablissement, that.idEtablissement);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
