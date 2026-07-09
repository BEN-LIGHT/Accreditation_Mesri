package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;
import univ.gov.campusfaso.accreditations_service.dto.AffectationDossierDTO;

import java.util.List;

/**
 * Affectation des dossiers aux commissaires experts et saisie de leur
 * analyse approfondie (cahier §2 — commission d'évaluation).
 */
public interface AffectationDossierService {

    /** Affecte un dossier à un commissaire (ADMIN / AGENT_INSTRUCTEUR). */
    AffectationDossierDTO affecter(Long idCommissaire, Long idDemande);

    /** Dossiers affectés à un commissaire, du plus récent au plus ancien. */
    List<AffectationDossierDTO> findByCommissaire(Long idCommissaire);

    /** Dossiers affectés au commissaire dont l'email correspond au compte connecté. */
    List<AffectationDossierDTO> findMesAffectations(String emailCommissaire);

    /** Le commissaire soumet son analyse approfondie (avis + commentaire). */
    AffectationDossierDTO evaluer(Long idAffectation, EAvis avis, String commentaire);
}
