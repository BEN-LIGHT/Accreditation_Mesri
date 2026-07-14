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
@Table(name="type_etablissement")
public class TypeEtablissement extends AbstractAuditingEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_etablissement")
    private Long idTypeEtablissement;

    @Column(name = "libelle_type_etablissement")
    private String libelleTypeEtablissement;

    @Column(name = "description", length = 500)
    private String description;

    @OneToMany(mappedBy = "typeEtablissement", orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Etablissement> etablissements =  new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TypeEtablissement that)) return false;
        return idTypeEtablissement != null && Objects.equals(idTypeEtablissement, that.idTypeEtablissement);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
