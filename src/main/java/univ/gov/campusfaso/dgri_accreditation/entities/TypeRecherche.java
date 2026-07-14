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
@Table(name = "type_recherche")
public class TypeRecherche extends AbstractAuditingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_recherche")
    private Long idTypeRecherche;

    @Column(name = "libelle_type_recherche")
    private String libelleTypeRecherche;

    @Column(name = "description", length = 500)
    private String description;

    @OneToMany(mappedBy = "typeRecherche", orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Etablissement> etablissements = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TypeRecherche that)) return false;
        return idTypeRecherche != null && Objects.equals(idTypeRecherche, that.idTypeRecherche);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
