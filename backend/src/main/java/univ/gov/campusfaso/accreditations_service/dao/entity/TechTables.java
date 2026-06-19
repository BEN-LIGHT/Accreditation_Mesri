package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.*;

import javax.persistence.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tech_tables")
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
public class TechTables extends AbstractAuditingEntity {
    /**
     * Identifiant de la table.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tech_tables_seq")
    @SequenceGenerator(name = "tech_tables_seq", sequenceName = "sequence_tech_tables", initialValue = 101,
            allocationSize = 1)
    @Column(name = "id_tech_tables")
    private Integer idTable;

    @Column(name = "nom_tech_tables")
    private String nomTable;

    @Column(name = "description")
    private String description;

    @Column(name = "fg_tables")
    private Boolean actif;

}
