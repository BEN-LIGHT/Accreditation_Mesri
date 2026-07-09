package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.CommissaireExpertDTO;

import java.util.List;

/**
 * Service pour la gestion des commissaires experts.
 * Fournit les opérations CRUD et les requêtes métier.
 */
public interface CommissaireExpertService {

    /**
     * Récupère tous les commissaires (actifs et inactifs).
     *
     * @return Liste complète des commissaires
     */
    List<CommissaireExpertDTO> findAll();

    /**
     * Récupère un commissaire par son ID.
     *
     * @param id L'identifiant du commissaire
     * @return Le DTO du commissaire, ou null si non trouvé
     */
    CommissaireExpertDTO findById(Long id);

    /**
     * Récupère tous les commissaires actifs.
     *
     * @return Liste des commissaires avec actif = true
     */
    List<CommissaireExpertDTO> findAllActifs();

    /**
     * Récupère les commissaires par spécialité.
     *
     * @param specialite Le domaine d'expertise
     * @return Liste des commissaires dans ce domaine
     */
    List<CommissaireExpertDTO> findBySpecialite(String specialite);

    /**
     * Récupère les commissaires actifs d'une spécialité spécifique.
     * Utilisé pour affecter des dossiers.
     *
     * @param specialite Le domaine d'expertise
     * @return Liste des commissaires actifs dans ce domaine
     */
    List<CommissaireExpertDTO> findBySpecialiteAndActif(String specialite);

    /**
     * Crée un nouveau commissaire expert.
     *
     * @param commissaireExpertDTO Les données du commissaire à créer
     * @return Le DTO du commissaire créé
     */
    CommissaireExpertDTO create(CommissaireExpertDTO commissaireExpertDTO);

    /**
     * Met à jour un commissaire existant.
     *
     * @param id L'identifiant du commissaire
     * @param commissaireExpertDTO Les nouvelles données
     * @return Le DTO du commissaire mis à jour
     */
    CommissaireExpertDTO update(Long id, CommissaireExpertDTO commissaireExpertDTO);

    /**
     * Active un commissaire (change actif = true).
     *
     * @param id L'identifiant du commissaire
     * @return Le DTO du commissaire activé
     */
    CommissaireExpertDTO activate(Long id);

    /**
     * Désactive un commissaire (change actif = false).
     *
     * @param id L'identifiant du commissaire
     * @return Le DTO du commissaire désactivé
     */
    CommissaireExpertDTO deactivate(Long id);

    /**
     * Supprime un commissaire.
     *
     * @param id L'identifiant du commissaire
     */
    void delete(Long id);

    /**
     * Vérifie si un commissaire est actif et existe.
     *
     * @param id L'identifiant du commissaire
     * @return true si actif, false sinon
     */
    boolean isActive(Long id);

    /**
     * Compte le nombre de commissaires pour une spécialité.
     *
     * @param specialite Le domaine d'expertise
     * @return Nombre de commissaires
     */
    long countBySpecialite(String specialite);
}
