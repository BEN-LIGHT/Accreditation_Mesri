package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeEquipe;

import java.util.List;

@Repository
public interface TypeEquipeRepository extends JpaRepository<TypeEquipe, Long> {
    List<TypeEquipe> findByTypeEtablissementIdTypeEtablissement(Long idTypeEtablissement);
}
