package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Équipe qu'un promoteur peut constituer au sein de son établissement
 * (cahier : diagramme de classe, "EQUIPE" — PROMOTEUR "peut avoir" EQUIPE).
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "equipe")
public class Equipe extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_equipe")
    private Long idEquipe;

    @Column(name = "libelle_equipe")
    private String libelleEquipe;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_type_equipe")
    private TypeEquipe typeEquipe;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_promoteur")
    private Promoteur promoteur;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipe that)) return false;
        return idEquipe != null && Objects.equals(idEquipe, that.idEquipe);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
