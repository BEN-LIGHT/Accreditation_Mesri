package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.TableauDeBordDTO;

/**
 * Service du tableau de bord : produit la synthèse chiffrée des demandes
 * d'accréditation, adaptée au rôle de l'utilisateur connecté.
 */
public interface TableauDeBordService {

    /**
     * Construit le tableau de bord de l'utilisateur courant.
     * - Promoteur : statistiques de SES demandes (jointure par email).
     * - Agent / Admin (ou mode dev sans authentification) : toute la file.
     */
    TableauDeBordDTO obtenirTableauDeBord();
}
