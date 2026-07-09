package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;

import javax.persistence.*;
import java.time.Instant;

/**
 * Trace chaque changement de statut d'une demande d'accréditation
 * (cahier §5.2), indépendamment du journal d'audit générique : permet de
 * reconstituer la chronologie complète d'un dossier pour le promoteur et
 * l'agent instructeur sans avoir à parser les entrées de JournalAudit.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "historique_statut_demande")
public class HistoriqueStatutDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historique_statut_demande")
    private Long idHistoriqueStatutDemande;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_demande_accreditation")
    private DemandeAccreditation demandeAccreditation;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut")
    private EStatutDemande ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false)
    private EStatutDemande nouveauStatut;

    @Column(name = "date_changement", nullable = false)
    private Instant dateChangement = Instant.now();

    @Column(name = "commentaire", length = 2000)
    private String commentaire;

    @Column(name = "changed_by", length = 100)
    private String changedBy;
}
