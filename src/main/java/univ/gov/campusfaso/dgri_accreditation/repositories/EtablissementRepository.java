package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutEtablissement;

import java.util.List;

@Repository
public interface EtablissementRepository extends JpaRepository<Etablissement, Long> {

    /** Liste des établissements ayant un statut donné (utile pour le répertoire). */
    List<Etablissement> findByStatutEtablissement(EStatutEtablissement statut);

    /** Filtre du répertoire par région. */
    List<Etablissement> findByStatutEtablissementAndRegion(EStatutEtablissement statut, String region);
}
