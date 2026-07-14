package univ.gov.campusfaso.dgri_accreditation.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Arrêté d'accréditation généré automatiquement par la plateforme
 * lorsqu'une demande aboutit favorablement (cahier §7.1 et §7.2).
 *
 * Le numéro unique a le format : BUR-RES-AAAA-XXXX
 *   BUR  = Burkina Faso
 *   RES  = Établissement de Recherche
 *   AAAA = année
 *   XXXX = séquence
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "arrete")
public class Arrete extends AbstractAuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_arrete")
    private Long idArrete;

    /** Numéro unique BUR-RES-AAAA-XXXX. */
    @Column(name = "numero_arrete", nullable = false, unique = true, length = 50)
    private String numeroArrete;

    /** Date de signature / génération de l'arrêté. */
    @Column(name = "date_signature", nullable = false)
    private LocalDate dateSignature;

    /** Date d'expiration de l'accréditation (généralement à +N années). */
    @Column(name = "date_expiration")
    private LocalDate dateExpiration;

    /** Chemin relatif du fichier PDF stocké sur le serveur. */
    @Column(name = "chemin_pdf", length = 500)
    private String cheminPdf;

    /** Contenu du QR Code (URL de vérification publique). */
    @Column(name = "url_verification", length = 500)
    private String urlVerification;

    /** Demande dont cet arrêté est l'aboutissement. */
    @OneToOne(optional = false)
    @JoinColumn(name = "id_demande_accreditation", unique = true)
    private DemandeAccreditation demandeAccreditation;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Arrete that)) return false;
        return idArrete != null && Objects.equals(idArrete, that.idArrete);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
