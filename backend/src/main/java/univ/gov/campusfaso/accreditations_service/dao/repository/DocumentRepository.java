package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.Document;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    /** Nombre de pièces déposées sur une demande. Utilisé pour RG-03. */
    long countByDemandeAccreditationIdDemandeAccreditation(Long idDemande);

    /**
     * Les pièces rattachées à une demande, filtrées directement en base
     * (WHERE id_demande = ?) plutôt qu'en chargeant toute la table puis en
     * filtrant en mémoire. Sert la page d'instruction (agent) et la modale
     * d'analyse (commissaire).
     */
    List<Document> findByDemandeAccreditationIdDemandeAccreditation(Long idDemande);
}
