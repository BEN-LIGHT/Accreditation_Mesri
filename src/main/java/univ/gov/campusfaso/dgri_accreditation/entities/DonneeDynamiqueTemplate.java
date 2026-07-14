package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.dgri_accreditation.enums.ETypeDonnee;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * Définition d'un champ dynamique de formulaire pour un type de demande
 * (diagramme : "DONNES DYNAMYQUE", TYPE DEMANDE --contient--> DONNES DYNAMYQUE).
 *
 * Catalogue paramétrable par l'administrateur ; ne porte pas de valeur —
 * les valeurs soumises par dossier sont dans {@link DonneeDynamiqueValeur}.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "donnee_dynamique_template")
public class DonneeDynamiqueTemplate implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_donnee_dynamique_template")
    private Long idDonneeDynamiqueTemplate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_type_demande")
    private TypeDemande typeDemande;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_donnee", nullable = false)
    private ETypeDonnee typeDonnee;

    @Column(name = "obligatoire", nullable = false)
    private boolean obligatoire = false;

    @Column(name = "intitule", nullable = false, length = 255)
    private String intitule;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "ordre_affichage")
    private int ordreAffichage;

    /** Clé technique stable pour retrouver la valeur (indépendante de l'intitulé affiché, modifiable sans casser les données existantes). */
    @Column(name = "semantique", length = 100)
    private String semantique;

    /** Pertinent seulement si {@code typeDonnee == FICHIER} : nombre de fichiers autorisés. */
    @Column(name = "nombre_fichier")
    private Integer nombreFichier;

    @Column(name = "peut_ajouter_description", nullable = false)
    private boolean peutAjouterDescription = false;
}
