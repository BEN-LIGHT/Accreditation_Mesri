package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Catalogue des types d'équipe pertinents pour un type d'établissement
 * donné (cahier : diagramme de classe, "Type Equipe").
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "type_equipe")
public class TypeEquipe extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_equipe")
    private Long idTypeEquipe;

    @Column(name = "libelle_type_equipe")
    private String libelleTypeEquipe;

    /** Effectif standard attendu pour ce type d'équipe. */
    @Column(name = "nombre_personne")
    private Integer nombrePersonne;

    /** Type d'établissement auquel ce type d'équipe se rattache. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_type_etablissement")
    private TypeEtablissement typeEtablissement;

    @OneToMany(mappedBy = "typeEquipe", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Equipe> equipes = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TypeEquipe that)) return false;
        return idTypeEquipe != null && Objects.equals(idTypeEquipe, that.idTypeEquipe);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
