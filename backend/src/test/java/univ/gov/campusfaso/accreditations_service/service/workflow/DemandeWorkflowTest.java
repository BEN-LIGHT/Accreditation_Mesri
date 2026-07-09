package univ.gov.campusfaso.accreditations_service.service.workflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutDemande;
import univ.gov.campusfaso.accreditations_service.exception.TransitionInterditeException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test unitaire PUR de la state machine du workflow d'accréditation.
 *
 * Aucun mock, aucune base, aucun contexte Spring : {@link DemandeWorkflow}
 * est une classe utilitaire statique, on l'appelle directement. C'est le
 * cœur des invariants du cycle de vie d'une demande (cahier §5.2).
 */
class DemandeWorkflowTest {

    /**
     * Toutes les transitions du circuit normal doivent être autorisées.
     * JUnit 5 convertit automatiquement chaque chaîne CSV en valeur d'enum,
     * ce qui permet de décrire la table des transitions de façon lisible.
     */
    @ParameterizedTest
    @CsvSource({
            "BROUILLON, SOUMISE",
            "SOUMISE, EN_INSTRUCTION",
            "EN_INSTRUCTION, COMPLEMENTS_REQUIS",
            "EN_INSTRUCTION, EN_EVALUATION",
            "COMPLEMENTS_REQUIS, EN_INSTRUCTION",
            "EN_EVALUATION, RESULTATS_UPLOADES",
            "RESULTATS_UPLOADES, ACCREDITEE",
            "RESULTATS_UPLOADES, REJETEE"
    })
    void transitionsDuCycleNormal_sontAutorisees(EStatutDemande depuis, EStatutDemande vers) {
        assertThat(DemandeWorkflow.estAutorisee(depuis, vers)).isTrue();
    }

    /**
     * Les "raccourcis" et retours en arrière interdits ne doivent jamais
     * passer : c'est ce qui empêche, par ex., d'accréditer un brouillon ou
     * de rouvrir un dossier déjà rejeté.
     */
    @ParameterizedTest
    @CsvSource({
            "BROUILLON, EN_INSTRUCTION",   // saute la soumission
            "BROUILLON, ACCREDITEE",       // saute tout le circuit
            "SOUMISE, ACCREDITEE",         // ni instruction ni évaluation
            "EN_INSTRUCTION, ACCREDITEE",  // pas d'évaluation
            "EN_EVALUATION, ACCREDITEE",   // résultats pas encore déposés
            "REJETEE, EN_INSTRUCTION",     // rouvrir un dossier rejeté
            "ACCREDITEE, REJETEE"          // revenir sur une décision finale
    })
    void transitionsHorsCircuit_sontInterdites(EStatutDemande depuis, EStatutDemande vers) {
        assertThat(DemandeWorkflow.estAutorisee(depuis, vers)).isFalse();
    }

    /** Les états terminaux n'ont AUCUNE transition sortante, quelle que soit la cible. */
    @Test
    void etatsTerminaux_nOntAucuneTransitionSortante() {
        for (EStatutDemande vers : EStatutDemande.values()) {
            assertThat(DemandeWorkflow.estAutorisee(EStatutDemande.ACCREDITEE, vers)).isFalse();
            assertThat(DemandeWorkflow.estAutorisee(EStatutDemande.REJETEE, vers)).isFalse();
        }
    }

    /** La version "assert" ne lève rien quand la transition est légale. */
    @Test
    void assertTransitionAutorisee_neLevePasQuandAutorisee() {
        assertThatCode(() ->
                DemandeWorkflow.assertTransitionAutorisee(EStatutDemande.BROUILLON, EStatutDemande.SOUMISE))
                .doesNotThrowAnyException();
    }

    /** La version "assert" lève {@link TransitionInterditeException} quand c'est illégal. */
    @Test
    void assertTransitionAutorisee_leveQuandInterdite() {
        assertThatThrownBy(() ->
                DemandeWorkflow.assertTransitionAutorisee(EStatutDemande.BROUILLON, EStatutDemande.ACCREDITEE))
                .isInstanceOf(TransitionInterditeException.class)
                .hasMessageContaining("Transition interdite");
    }
}
