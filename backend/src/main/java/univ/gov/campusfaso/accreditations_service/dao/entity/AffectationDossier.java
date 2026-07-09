package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutAffectation;

import javax.persistence.*;
import java.time.Instant;

/**
 * Affecte un dossier de demande d'accréditation à un commissaire expert pour
 * qu'il en mène l'analyse approfondie (cahier §2 — commission d'évaluation).
 *
 * Remplace le champ {@code CommissaireExpert.demandesAssignees} qui était
 * {@code @Transient} et jamais alimenté : il n'existait jusqu'ici aucun
 * mécanisme réel d'affectation.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "affectation_dossier")
public class AffectationDossier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_affectation")
    private Long idAffectation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_commissaire")
    private CommissaireExpert commissaireExpert;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_demande_accreditation")
    private DemandeAccreditation demandeAccreditation;

    @Column(name = "date_affectation", nullable = false)
    private Instant dateAffectation = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_affectation", nullable = false)
    private EStatutAffectation statutAffectation = EStatutAffectation.EN_ATTENTE;

    /** Avis rendu par le commissaire à l'issue de son analyse approfondie. */
    @Enumerated(EnumType.STRING)
    @Column(name = "avis")
    private EAvis avis;

    /** Rapport / commentaire d'analyse du commissaire. */
    @Column(name = "commentaire", length = 4000)
    private String commentaire;

    @Column(name = "date_evaluation")
    private Instant dateEvaluation;
}
