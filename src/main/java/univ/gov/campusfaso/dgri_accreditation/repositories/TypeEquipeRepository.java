package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEquipe;

import java.util.List;

@Repository
public interface TypeEquipeRepository extends JpaRepository<TypeEquipe, Long> {
    List<TypeEquipe> findByTypeEtablissementIdTypeEtablissement(Long idTypeEtablissement);
}
