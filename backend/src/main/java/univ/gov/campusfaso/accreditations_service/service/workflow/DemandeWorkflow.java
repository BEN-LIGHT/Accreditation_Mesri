package univ.gov.campusfaso.accreditations_service.service.workflow;

import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;
import univ.gov.campusfaso.accreditations_service.exception.TransitionInterditeException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * State machine du cycle de vie d'une demande d'accréditation (cahier §5.2).
 *
 * Centralise la table des transitions autorisées : on ne peut pas modifier
 * le statut d'une demande à la main n'importe où dans le code, il faut
 * passer par {@link #assertTransitionAutorisee(EStatutDemande, EStatutDemande)}.
 *
 * Cela évite les bugs du type "passer de BROUILLON à ACCREDITEE sans étape
 * intermédiaire" ou "rouvrir un dossier déjà rejeté".
 */
public final class DemandeWorkflow {

    /** Pour chaque état, l'ensemble des états cibles autorisés. */
    private static final Map<EStatutDemande, Set<EStatutDemande>> TRANSITIONS = new EnumMap<>(EStatutDemande.class);

    static {
        TRANSITIONS.put(EStatutDemande.BROUILLON, EnumSet.of(EStatutDemande.SOUMISE));

        TRANSITIONS.put(EStatutDemande.SOUMISE, EnumSet.of(EStatutDemande.EN_INSTRUCTION));

        TRANSITIONS.put(EStatutDemande.EN_INSTRUCTION, EnumSet.of(
                EStatutDemande.COMPLEMENTS_REQUIS,
                EStatutDemande.EN_EVALUATION));

        TRANSITIONS.put(EStatutDemande.COMPLEMENTS_REQUIS, EnumSet.of(EStatutDemande.EN_INSTRUCTION));

        // EN_EVALUATION a deux chemins possibles :
        //  - le chemin agent existant (upload PV puis /finaliser) via RESULTATS_UPLOADES ;
        //  - le chemin direct par un commissaire expert (validerParCommissaire), qui
        //    court-circuite RESULTATS_UPLOADES.
        TRANSITIONS.put(EStatutDemande.EN_EVALUATION, EnumSet.of(
                EStatutDemande.RESULTATS_UPLOADES,
                EStatutDemande.EN_COURS_ACCREDITATION,
                EStatutDemande.REJETEE));

        TRANSITIONS.put(EStatutDemande.RESULTATS_UPLOADES, EnumSet.of(
                EStatutDemande.ACCREDITEE,
                EStatutDemande.REJETEE));

        // États terminaux : aucune transition sortante.
        TRANSITIONS.put(EStatutDemande.EN_COURS_ACCREDITATION, EnumSet.noneOf(EStatutDemande.class));
        TRANSITIONS.put(EStatutDemande.ACCREDITEE, EnumSet.noneOf(EStatutDemande.class));
        TRANSITIONS.put(EStatutDemande.REJETEE, EnumSet.noneOf(EStatutDemande.class));
    }

    private DemandeWorkflow() {
        // Utilitaire statique, pas d'instanciation.
    }

    /** Vrai si la transition est autorisée par la state machine. */
    public static boolean estAutorisee(EStatutDemande depuis, EStatutDemande vers) {
        return TRANSITIONS.getOrDefault(depuis, EnumSet.noneOf(EStatutDemande.class)).contains(vers);
    }

    /**
     * Vérifie que la transition est autorisée et lève une exception sinon.
     * À appeler systématiquement avant de modifier le statut d'une demande.
     */
    public static void assertTransitionAutorisee(EStatutDemande depuis, EStatutDemande vers) {
        if (!estAutorisee(depuis, vers)) {
            throw new TransitionInterditeException(depuis, vers);
        }
    }
}
