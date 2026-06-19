package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeRecherche;

@Repository
public interface TypeRechercheRepository extends JpaRepository<TypeRecherche, Long> {
}
