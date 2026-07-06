package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.CommissaireExpert;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité CommissaireExpert.
 * Fournit les méthodes CRUD et des requêtes métier spécifiques.
 */
@Repository
public interface CommissaireExpertRepository extends JpaRepository<CommissaireExpert, Long> {

    /**
     * Trouve tous les commissaires actifs.
     *
     * @return Liste des commissaires avec actif = true
     */
    List<CommissaireExpert> findByActif(Boolean actif);

    /**
     * Trouve tous les commissaires avec un domaine d'expertise spécifique.
     *
     * @param specialite Le domaine d'expertise à rechercher
     * @return Liste des commissaires avec cette spécialité
     */
    List<CommissaireExpert> findBySpecialite(String specialite);

    /**
     * Combine les deux conditions : specialité et statut actif.
     * Utile pour affecter des dossiers aux commissaires compétents et actifs.
     *
     * @param specialite Le domaine d'expertise
     * @param actif Le statut d'activité
     * @return Liste des commissaires actifs dans ce domaine
     */
    List<CommissaireExpert> findBySpecialiteAndActif(String specialite, Boolean actif);

    /**
     * Vérifie si un commissaire avec l'ID donné existe et est actif.
     *
     * @param id L'identifiant du commissaire
     * @return true si commissaire existe et actif, false sinon
     */
    @Query("SELECT COUNT(c) > 0 FROM CommissaireExpert c WHERE c.id = :id AND c.actif = true")
    boolean isCommissaireActif(@Param("id") Long id);

    /**
     * Compte le nombre de commissaires avec une spécialité donnée.
     *
     * @param specialite Le domaine d'expertise
     * @return Nombre de commissaires avec cette spécialité
     */
    long countBySpecialite(String specialite);
}
