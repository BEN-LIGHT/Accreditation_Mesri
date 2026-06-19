package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.Etablissement;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutEtablissement;

import java.util.List;

@Repository
public interface EtablissementRepository extends JpaRepository<Etablissement, Long> {

    /** Liste des établissements ayant un statut donné (utile pour le répertoire). */
    List<Etablissement> findByStatutEtablissement(EStatutEtablissement statut);

    /** Filtre du répertoire par région. */
    List<Etablissement> findByStatutEtablissementAndRegion(EStatutEtablissement statut, String region);
}
