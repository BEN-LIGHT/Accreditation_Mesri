package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.entities.CritereEligibilite;
import univ.gov.campusfaso.dgri_accreditation.enums.ENiveauCritere;
import univ.gov.campusfaso.dgri_accreditation.repositories.CritereEligibiliteRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CritereEligibiliteServiceTest {

    @Mock
    private CritereEligibiliteRepository repository;

    private CritereEligibiliteService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        service = new CritereEligibiliteService(repository);
    }

    private CritereEligibilite critere(String libelle, ENiveauCritere niveau) {
        CritereEligibilite c = new CritereEligibilite();
        c.setLibelle(libelle);
        c.setNiveau(niveau);
        return c;
    }

    @Test
    void critereEnVigueur_delegueAuRepository() {
        CritereEligibilite c = critere("Piece A", ENiveauCritere.OBLIGATOIRE);
        when(repository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(1L), any(LocalDate.class))).thenReturn(List.of(c));

        assertThat(service.critereEnVigueur(1L)).containsExactly(c);
    }

    @Test
    void verifier_tousCriteresSatisfaits_estEligible() {
        CritereEligibilite c1 = critere("Piece A", ENiveauCritere.OBLIGATOIRE);
        when(repository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(1L), any(LocalDate.class))).thenReturn(List.of(c1));

        CritereEligibiliteService.RapportEligibilite rapport = service.verifier(1L, c -> true);

        assertThat(rapport.estEligible()).isTrue();
        assertThat(rapport.manquantsBloquants()).isEmpty();
        assertThat(rapport.avertissements()).isEmpty();
    }

    @Test
    void verifier_critereObligatoireManquant_bloque() {
        CritereEligibilite c1 = critere("Piece A", ENiveauCritere.OBLIGATOIRE);
        when(repository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(1L), any(LocalDate.class))).thenReturn(List.of(c1));

        CritereEligibiliteService.RapportEligibilite rapport = service.verifier(1L, c -> false);

        assertThat(rapport.estEligible()).isFalse();
        assertThat(rapport.manquantsBloquants()).containsExactly(c1);
        assertThat(rapport.libellesManquants()).containsExactly("Piece A");
    }

    @Test
    void verifier_critereRecommandeManquant_avertitSansBloquer() {
        CritereEligibilite c1 = critere("Piece B", ENiveauCritere.RECOMMANDE);
        when(repository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(1L), any(LocalDate.class))).thenReturn(List.of(c1));

        CritereEligibiliteService.RapportEligibilite rapport = service.verifier(1L, c -> false);

        assertThat(rapport.estEligible()).isTrue();
        assertThat(rapport.avertissements()).containsExactly(c1);
    }

    @Test
    void verifier_critereInformatifManquant_niBloqueNiAvertit() {
        CritereEligibilite c1 = critere("Piece C", ENiveauCritere.INFORMATIF);
        when(repository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(1L), any(LocalDate.class))).thenReturn(List.of(c1));

        CritereEligibiliteService.RapportEligibilite rapport = service.verifier(1L, c -> false);

        assertThat(rapport.estEligible()).isTrue();
        assertThat(rapport.manquantsBloquants()).isEmpty();
        assertThat(rapport.avertissements()).isEmpty();
    }

    @Test
    void verifier_aucunCritere_estEligibleParDefaut() {
        when(repository.findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                eq(1L), any(LocalDate.class))).thenReturn(List.of());

        CritereEligibiliteService.RapportEligibilite rapport = service.verifier(1L, (Predicate<CritereEligibilite>) c -> true);

        assertThat(rapport.estEligible()).isTrue();
    }
}
