package univ.gov.campusfaso.accreditations_service.dao.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Commissaire expert : membre de la commission d'évaluation des demandes d'accréditation.
 *
 * Représente un User avec le rôle COMMISSAIRE_EXPERT, enrichi avec des informations
 * spécifiques au domaine d'expertise et à la gestion des affectations de dossiers.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "commissaire_expert")
public class CommissaireExpert {

    /**
     * Identifiant unique du commissaire. Référence vers la table 'users'.
     * Contrainte de clé primaire et clé étrangère.
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * Domaine d'expertise du commissaire (ex: "Informatique", "Génie Civil", "Sciences").
     * Utilisé pour affecter les dossiers pertinents au commissaire.
     */
    @Column(name = "specialite", nullable = false, length = 255)
    private String specialite;

    /**
     * Diplômes ou qualifications du commissaire (texte libre ou liste).
     * Exemple: "PhD Informatique, Ingénieur ITIL"
     */
    @Column(name = "diplomes", columnDefinition = "TEXT")
    private String diplomes;

    /**
     * Nombre d'années d'expérience dans le domaine.
     */
    @Column(name = "experience_annees")
    private Integer experienceAnnees;

    /**
     * Statut d'activité du commissaire.
     * true = actif (peut consulter et exporter des dossiers)
     * false = inactif (accès restreint)
     */
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    /**
     * Date d'entrée du commissaire dans le système.
     */
    @Column(name = "created_date")
    private LocalDate createdDate;

    /**
     * Date de dernière mise à jour des informations du commissaire.
     */
    @Column(name = "last_modified_date")
    private LocalDate lastModifiedDate;

    /**
     * Relation vers l'entité User associée.
     * Charge lazy pour optimiser les requêtes.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id", insertable = false, updatable = false)
    @JsonIgnore
    private User user;

    /**
     * Dossiers affectés à ce commissaire pour analyse approfondie
     * (cf. {@link AffectationDossier}).
     */
    @OneToMany(mappedBy = "commissaireExpert", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<AffectationDossier> affectations = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDate.now();
        this.lastModifiedDate = LocalDate.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.lastModifiedDate = LocalDate.now();
    }
}
