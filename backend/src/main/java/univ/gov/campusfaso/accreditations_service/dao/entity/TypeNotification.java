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
@Table(name="type_notification")
public class TypeNotification extends AbstractAuditingEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_notification")
    private Long IdTypeNotification;

    @Column(name = "libelle_type_notification")
    private String libelleTypeNotification;

    @OneToMany(mappedBy = "typeNotification", orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications =  new ArrayList<>();
}
