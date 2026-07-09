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
@Table(name="type_document")
public class TypeDocument extends AbstractAuditingEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_document")
    private Long idTypeDocument;

    @Column(name = "libelle_type_document")
    private String libelleTypeDocument;

    @OneToMany(mappedBy = "typeDocument", orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Document> documents =  new ArrayList<>();
}
