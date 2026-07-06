package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.Instant;

/**
 * Historique d'un renouvellement d'accréditation (diagramme :
 * "RENOUVELLEMENT DEMANDE"). Corrige une perte d'historique réelle :
 * {@link univ.gov.campusfaso.accreditations_service.service.ArreteService#renouvelerAccreditation}
 * écrasait auparavant l'ancien numéro d'arrêté sans laisser de trace
 * structurée. Un enregistrement est créé à chaque renouvellement.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "renouvellement_demande")
public class RenouvellementDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_renouvellement")
    private Long idRenouvellement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_demande_accreditation")
    private DemandeAccreditation demandeAccreditation;

    @Column(name = "libelle", length = 255)
    private String libelle;

    @Column(name = "ancien_numero_accreditation", length = 50)
    private String ancienNumeroAccreditation;

    @Column(name = "nouveau_numero_accreditation", length = 50)
    private String nouveauNumeroAccreditation;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "date_renouvellement", nullable = false)
    private Instant dateRenouvellement = Instant.now();

    @Column(name = "renouvele_par", length = 100)
    private String renouvelePar;
}
