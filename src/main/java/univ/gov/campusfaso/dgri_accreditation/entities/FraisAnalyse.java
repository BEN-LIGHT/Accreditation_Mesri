package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Frais d'analyse paramétrables par type de demande (cahier UC05).
 * Chaque ligne définit le montant en vigueur à partir d'une date donnée.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "frais_analyse")
public class FraisAnalyse extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_frais_analyse")
    private Long idFraisAnalyse;

    /** Montant en FCFA. */
    @Column(name = "montant", nullable = false, precision = 12, scale = 0)
    private BigDecimal montant;

    /** Date d'entrée en vigueur du tarif. */
    @Column(name = "date_entree_vigueur", nullable = false)
    private LocalDate dateEntreeVigueur;

    /** Type de demande concerné (création, ouverture, transfert, etc.). */
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_type_demande")
    private TypeDemande typeDemande;

    /** Origine du diplôme du promoteur (LOCAL/ETRANGER), si le tarif en dépend. */
    @Column(name = "origine_diplome", length = 100)
    private String origineDiplome;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FraisAnalyse that)) return false;
        return idFraisAnalyse != null && Objects.equals(idFraisAnalyse, that.idFraisAnalyse);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
