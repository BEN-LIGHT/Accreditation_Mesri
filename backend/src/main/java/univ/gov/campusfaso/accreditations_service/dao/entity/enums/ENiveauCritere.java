package univ.gov.campusfaso.accreditations_service.dao.entity.enums;

/**
 * Niveau d'exigence d'un critère d'éligibilité (cahier §6.3.1).
 *
 * - OBLIGATOIRE : si non satisfait, la soumission de la demande est bloquée.
 * - RECOMMANDE  : avertissement affiché au promoteur mais soumission autorisée.
 * - INFORMATIF  : simple information, n'a pas d'effet bloquant.
 */
public enum ENiveauCritere {
    OBLIGATOIRE,
    RECOMMANDE,
    INFORMATIF
}
