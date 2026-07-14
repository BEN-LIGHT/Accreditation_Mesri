package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.dgri_accreditation.enums.EModePaiement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutPaiement;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Paiement des frais d'analyse d'une demande d'accréditation.
 * Lié à un agrégateur (ici Faso Arzéka) via la référence externe.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "paiement")
public class Paiement extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paiement")
    private Long idPaiement;

    /** Montant à payer, exprimé en FCFA (devise locale). */
    @Column(name = "montant", nullable = false, precision = 12, scale = 0)
    private BigDecimal montant;

    /** Mode de paiement choisi par le promoteur. */
    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false)
    private EModePaiement modePaiement;

    /** Statut courant du paiement (initialement EN_ATTENTE). */
    @Enumerated(EnumType.STRING)
    @Column(name = "statut_paiement", nullable = false)
    private EStatutPaiement statutPaiement = EStatutPaiement.EN_ATTENTE;

    /** Référence unique générée par Faso Arzéka (utilisée pour le callback). */
    @Column(name = "reference_externe", unique = true)
    private String referenceExterne;

    /** Date de confirmation (null tant que statutPaiement != VALIDE). */
    @Column(name = "date_paiement")
    private Instant datePaiement;

    /** Demande d'accréditation dont ce paiement règle les frais d'analyse. */
    @OneToOne(optional = false)
    @JoinColumn(name = "id_demande_accreditation", unique = true)
    private DemandeAccreditation demandeAccreditation;

    /** Libellé et description libres (diagramme), affichables sur un reçu. */
    @Column(name = "libelle", length = 255)
    private String libelle;

    @Column(name = "description", length = 1000)
    private String description;

    /**
     * URL de redirection vers la page de paiement hébergée par Faso Arzéka.
     * Non persistée : elle n'a de sens qu'au moment de l'initiation, pour être
     * transmise au frontend (qui y redirige le promoteur).
     */
    @Transient
    private String urlRedirection;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Paiement that)) return false;
        return idPaiement != null && Objects.equals(idPaiement, that.idPaiement);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
