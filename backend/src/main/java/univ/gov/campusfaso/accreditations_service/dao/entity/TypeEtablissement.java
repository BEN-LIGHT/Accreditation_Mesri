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
}
