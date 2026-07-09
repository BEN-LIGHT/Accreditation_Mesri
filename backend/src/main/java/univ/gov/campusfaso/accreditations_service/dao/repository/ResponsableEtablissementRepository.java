package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.ResponsableEtablissement;

@Repository
public interface ResponsableEtablissementRepository extends JpaRepository<ResponsableEtablissement, Long> {
}
