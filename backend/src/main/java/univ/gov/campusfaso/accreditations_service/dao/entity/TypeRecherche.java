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
@Table(name = "type_recherche")
public class TypeRecherche extends AbstractAuditingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_recherche")
    private Long IdTypeRecherche;

    @Column(name = "libelle_type_recherche")
    private String libelleTypeRecherche;

    @Column(name = "description", length = 500)
    private String description;

    @OneToMany(mappedBy = "typeRecherche", orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Etablissement> etablissements = new ArrayList<>();
}
