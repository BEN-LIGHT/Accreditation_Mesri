package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.dgri_accreditation.enums.ENiveauCritere;
import univ.gov.campusfaso.dgri_accreditation.enums.ETypeCritere;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Critère d'éligibilité paramétrable par l'administrateur DGRI (cahier §6.3.1).
 *
 * Chaque critère est rattaché à un type de demande et porte un niveau
 * d'exigence (OBLIGATOIRE, RECOMMANDE, INFORMATIF).
 *
 * Exemples : « le promoteur doit avoir un grade de docteur », « pièce X
 * obligatoire pour la création », etc.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "critere_eligibilite")
public class CritereEligibilite extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_critere_eligibilite")
    private Long idCritereEligibilite;

    /** Description claire du critère, lisible par le promoteur. */
    @Column(name = "libelle", nullable = false, length = 500)
    private String libelle;

    /** Type technique du critère (PIECE, QUALIFICATION, LOCALISATION, etc.). */
    @Column(name = "categorie", length = 50)
    private String categorie;

    /** Catégorie du critère au sens du diagramme (ADMINISTRATIF/SCIENTIFIQUE/FINANCIER). */
    @Enumerated(EnumType.STRING)
    @Column(name = "type_critere")
    private ETypeCritere typeCritere;

    /** Niveau d'exigence : bloquant ou non. */
    @Enumerated(EnumType.STRING)
    @Column(name = "niveau", nullable = false)
    private ENiveauCritere niveau;

    /** Date à partir de laquelle le critère s'applique. */
    @Column(name = "date_entree_vigueur", nullable = false)
    private LocalDate dateEntreeVigueur;

    /** Indique si le critère est actuellement actif. */
    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    /** Type de demande auquel ce critère s'applique. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_type_demande")
    private TypeDemande typeDemande;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CritereEligibilite that)) return false;
        return idCritereEligibilite != null && Objects.equals(idCritereEligibilite, that.idCritereEligibilite);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
