package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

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
}
