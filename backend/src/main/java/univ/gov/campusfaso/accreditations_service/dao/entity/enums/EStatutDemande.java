package univ.gov.campusfaso.accreditations_service.dao.entity.enums;

/**
 * Cycle de vie d'une demande d'accréditation (cahier des charges §5.2).
 *
 * Transitions autorisées :
 *
 *   BROUILLON           --soumission-->         SOUMISE
 *   SOUMISE             --prise en charge-->    EN_INSTRUCTION
 *   EN_INSTRUCTION      --demande complement--> COMPLEMENTS_REQUIS
 *   COMPLEMENTS_REQUIS  --soumission compl.-->  EN_INSTRUCTION
 *   EN_INSTRUCTION      --transmission-->       EN_EVALUATION   (HORS plateforme)
 *   EN_EVALUATION       --upload résultats-->   RESULTATS_UPLOADES
 *   RESULTATS_UPLOADES  --décision validée-->   ACCREDITEE  ou  REJETEE
 *
 * Toute autre transition est interdite (vérifiée par le service workflow).
 */
public enum EStatutDemande {
    BROUILLON,
    SOUMISE,
    EN_INSTRUCTION,
    COMPLEMENTS_REQUIS,
    EN_EVALUATION,
    RESULTATS_UPLOADES,
    ACCREDITEE,
    REJETEE
}
