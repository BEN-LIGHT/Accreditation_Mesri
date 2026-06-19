package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.Document;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    /** Nombre de pièces déposées sur une demande. Utilisé pour RG-03. */
    long countByDemandeAccreditationIdDemandeAccreditation(Long idDemande);
}
