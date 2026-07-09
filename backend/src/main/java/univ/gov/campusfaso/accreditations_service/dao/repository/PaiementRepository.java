package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.Paiement;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutPaiement;

import java.util.Optional;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    /** Recherche d'un paiement par la référence générée par Faso Arzéka. */
    Optional<Paiement> findByReferenceExterne(String referenceExterne);

    /** Recherche du paiement associé à une demande (relation 1-1). */
    Optional<Paiement> findByDemandeAccreditationIdDemandeAccreditation(Long idDemande);

    /**
     * Vrai si la demande possède un paiement à un statut donné.
     * Utilisé pour RG-04 : vérifier qu'un paiement VALIDE existe avant
     * d'autoriser l'instruction du dossier.
     */
    boolean existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(
            Long idDemande, EStatutPaiement statutPaiement);
}
