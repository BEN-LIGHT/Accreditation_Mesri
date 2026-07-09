package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "responsable_etablissement")
public class ResponsableEtablissement extends AbstractAuditingEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_responsable_etablissement")
	private Long idResponsableEtablissement;
	
	@Column(name = "nom", nullable = false)
	@NotBlank(message = "Le nom du responsable ne peut pas être vide.")
	private String nom;
	
	@Column(name = "prenom", nullable = false)
	private String prenom;
	
	@Column(name = "titre")
	private String titre;
	
	@Column(name = "grade_responsable")
	private String gradeResponsable;
	
	@Column(name = "date_nomination", nullable = false)
	private LocalDate dateNomination;
	
	@Column(name = "telephone")
	private String telephone;
	
	@Column(name = "email", nullable = false, unique = true)
	private String email;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "id_etablissement")
	private Etablissement etablissement;
	
}
