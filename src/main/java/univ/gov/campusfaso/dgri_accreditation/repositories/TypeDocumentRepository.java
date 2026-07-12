package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.Document;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDocument;

@Repository
public interface TypeDocumentRepository extends JpaRepository<TypeDocument, Long> {
	@Query("select t from TypeDocument t where t.libelleTypeDocument like :libelle")
	TypeDocument findTypeDocumentByLibelleTypeDocument(@Param("libelle") String libelle);
}

