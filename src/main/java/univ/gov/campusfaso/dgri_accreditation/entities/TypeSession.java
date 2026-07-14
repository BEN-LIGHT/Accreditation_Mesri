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
 * Catalogue des types de session d'accréditation (diagramme : "type session",
 * SESSION "+comporte" type session).
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "type_session")
public class TypeSession extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_session")
    private Long idTypeSession;

    @Column(name = "libelle_type_session")
    private String libelleTypeSession;

    @Column(name = "description", length = 500)
    private String description;

    @OneToMany(mappedBy = "typeSession", fetch = FetchType.LAZY)
    private List<SessionAccreditation> sessions = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TypeSession that)) return false;
        return idTypeSession != null && Objects.equals(idTypeSession, that.idTypeSession);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
