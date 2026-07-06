package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutPaiement;

import javax.persistence.*;
import java.time.Instant;

/**
 * Trace chaque changement de statut d'un paiement (initiation, validation,
 * échec) pour permettre l'audit financier sans avoir à parser JournalAudit.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "historique_paiement")
public class HistoriquePaiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historique_paiement")
    private Long idHistoriquePaiement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_paiement")
    private Paiement paiement;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut")
    private EStatutPaiement ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false)
    private EStatutPaiement nouveauStatut;

    @Column(name = "date_changement", nullable = false)
    private Instant dateChangement = Instant.now();

    @Column(name = "commentaire", length = 1000)
    private String commentaire;
}
