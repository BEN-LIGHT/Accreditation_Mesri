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
@Table(name = "type_demande")
public class TypeDemande extends AbstractAuditingEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_type_demande")
	private Long idTypeDemande;
	
	@Column(name = "libelle_type_demande")
	private String libelleTypeDemande;
	
	@OneToMany(mappedBy = "typeDemande", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<DemandeAccreditation> demandeAccreditations = new ArrayList<>();
	
}
