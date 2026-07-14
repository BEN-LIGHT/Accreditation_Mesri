package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Valeur soumise par un promoteur pour un champ dynamique donné, sur un
 * dossier donné (diagramme : "DONNE DYNAMIQUE demande").
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "donnee_dynamique_valeur")
public class DonneeDynamiqueValeur extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_donnee_dynamique_valeur")
    private Long idDonneeDynamiqueValeur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_demande_accreditation")
    private DemandeAccreditation demandeAccreditation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_donnee_dynamique_template")
    private DonneeDynamiqueTemplate template;

    @Column(name = "valeur", length = 2000)
    private String valeur;

    /** Soft-delete propre à cette table (indépendant du `Statut` générique de AbstractAuditingEntity). */
    @Column(name = "est_supprime", nullable = false)
    private boolean estSupprime = false;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DonneeDynamiqueValeur that)) return false;
        return idDonneeDynamiqueValeur != null && Objects.equals(idDonneeDynamiqueValeur, that.idDonneeDynamiqueValeur);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
