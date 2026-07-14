package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Demande d'accréditation : agrégat racine du workflow (cahier §5).
 *
 * Rattache : un type de demande, un promoteur, un établissement,
 * éventuellement une session, et porte le statut courant du cycle de vie.
 *
 * Les champs liés à la décision (numéro, dates, motifs) restent vides
 * tant que la commission n'a pas rendu son avis.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "demande_accreditation")
public class DemandeAccreditation extends AbstractAuditingEntity {

    // PK : nom de colonne en ASCII pur (anciennement "id_demande_accréditation").
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_demande_accreditation")
    private Long idDemandeAccreditation;

    @Column(name = "libelle_demande")
    private String libelleDemande;

    @Column(name = "date_soumission")
    private Instant dateSoumission;

    /** État courant du dossier dans le workflow (cahier §5.2). */
    @Enumerated(EnumType.STRING)
    @Column(name = "statut_demande", nullable = false)
    private EStatutDemande statutDemande = EStatutDemande.BROUILLON;

    /** Avis de la commission (renseigné après upload des résultats). */
    @Enumerated(EnumType.STRING)
    @Column(name = "avis")
    private EAvis avis;

    /**
     * Numéro unique BUR-RES-AAAA-XXXX généré lors de l'accréditation.
     * Null tant que la demande n'a pas abouti favorablement.
     */
    @Column(name = "numero_accreditation", unique = true, length = 50)
    private String numeroAccreditation;

    /** Date à laquelle la décision finale a été enregistrée. */
    @Column(name = "date_decision")
    private LocalDate dateDecision;

    /** Date d'entrée en vigueur de l'accréditation (si accordée). */
    @Column(name = "date_validite")
    private LocalDate dateValidite;

    /** Date d'expiration de l'accréditation (si accordée). */
    @Column(name = "date_expiration")
    private LocalDate dateExpiration;

    /** Motif renseigné par l'agent en cas de demande de compléments. */
    @Column(name = "motif_complements", length = 2000)
    private String motifComplements;

    /** Motif renseigné par l'agent en cas de rejet. */
    @Column(name = "motif_rejet", length = 2000)
    private String motifRejet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_session")
    private SessionAccreditation sessionAccreditation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_type_demande")
    private TypeDemande typeDemande;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_promoteur")
    private Promoteur promoteur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_etablissement")
    private Etablissement etablissement;

    @OneToMany(mappedBy = "demandeAccreditation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Document> documents;

    @OneToMany(mappedBy = "demandeAccreditation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DemandeAccreditation that)) return false;
        return idDemandeAccreditation != null && Objects.equals(idDemandeAccreditation, that.idDemandeAccreditation);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
