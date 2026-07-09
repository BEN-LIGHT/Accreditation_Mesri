package univ.gov.campusfaso.accreditations_service.dao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;

import javax.persistence.*;
import java.time.Instant;

/**
 * Formalise en base le procès-verbal de délibération de la commission
 * d'évaluation, jusqu'ici uniquement stocké sur disque
 * ({uploadDir}/resultats/{id}.{extension}) sans trace d'auteur ni de date
 * fiable. Une demande n'a qu'un seul résultat de délibération courant
 * (ré-upload = mise à jour de la même ligne), à l'image d'Arrete/Paiement.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "resultat_deliberation")
public class ResultatDeliberation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resultat_deliberation")
    private Long idResultatDeliberation;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_demande_accreditation", unique = true)
    private DemandeAccreditation demandeAccreditation;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false)
    private EAvis decision;

    @Column(name = "motif", length = 2000)
    private String motif;

    @Column(name = "chemin_fichier_pv", length = 500)
    private String cheminFichierPv;

    @Column(name = "uploade_par", length = 100)
    private String uploadePar;

    @Column(name = "uploade_le", nullable = false)
    private Instant uploadeLe = Instant.now();
}
