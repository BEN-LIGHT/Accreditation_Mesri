package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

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
}
