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
@Table(name="type_notification")
public class TypeNotification extends AbstractAuditingEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_notification")
    private Long idTypeNotification;

    @Column(name = "libelle_type_notification")
    private String libelleTypeNotification;

    @OneToMany(mappedBy = "typeNotification", orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications =  new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TypeNotification that)) return false;
        return idTypeNotification != null && Objects.equals(idTypeNotification, that.idTypeNotification);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
