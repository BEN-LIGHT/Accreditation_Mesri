package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof TypeDemande that)) return false;
		return idTypeDemande != null && Objects.equals(idTypeDemande, that.idTypeDemande);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
