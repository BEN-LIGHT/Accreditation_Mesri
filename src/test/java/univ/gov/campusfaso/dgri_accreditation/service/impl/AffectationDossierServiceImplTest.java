package univ.gov.campusfaso.dgri_accreditation.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.AffectationDossierDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.AffectationDossier;
import univ.gov.campusfaso.dgri_accreditation.entities.CommissaireExpert;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.SessionAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.User;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.AffectationDossierRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.CommissaireExpertRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.UserRepository;
import univ.gov.campusfaso.dgri_accreditation.service.AffectationDossierService;
import univ.gov.campusfaso.dgri_accreditation.service.AuditService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AffectationDossierServiceImplTest {

    @Mock
    private AffectationDossierRepository affectationDossierRepository;

    @Mock
    private CommissaireExpertRepository commissaireExpertRepository;

    @Mock
    private DemandeAccreditationRepository demandeAccreditationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private DateFormatter dateFormatter;

    @Mock
    private AffectationDossierService self;

    private AffectationDossierServiceImpl affectationDossierService;

    @BeforeEach
    void setUp() {
        affectationDossierService = new AffectationDossierServiceImpl(
                affectationDossierRepository, commissaireExpertRepository,
                demandeAccreditationRepository, userRepository, auditService, dateFormatter, self);
    }

    private DemandeAccreditation demandeAvecTypeEtSession() {
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(7L);
        demande.setLibelleDemande("Dossier X");
        TypeDemande type = new TypeDemande();
        type.setLibelleTypeDemande("Creation");
        demande.setTypeDemande(type);
        SessionAccreditation session = new SessionAccreditation();
        session.setIdSession(3L);
        session.setLibelleSession("Session 2026");
        demande.setSessionAccreditation(session);
        return demande;
    }

    @Test
    void affecter_unknownCommissaire_throwsResourceNotFoundException() {
        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationDossierService.affecter(1L, 7L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void affecter_unknownDemande_throwsResourceNotFoundException() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(1L);
        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(commissaire));
        when(demandeAccreditationRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationDossierService.affecter(1L, 7L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void affecter_valid_savesAndTracesAuditWithTypeAndSession() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(1L);
        commissaire.setSpecialite("Informatique");
        DemandeAccreditation demande = demandeAvecTypeEtSession();
        AffectationDossier saved = new AffectationDossier();
        saved.setIdAffectation(42L);
        saved.setCommissaireExpert(commissaire);
        saved.setDemandeAccreditation(demande);

        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(commissaire));
        when(demandeAccreditationRepository.findById(7L)).thenReturn(Optional.of(demande));
        when(affectationDossierRepository.save(any(AffectationDossier.class))).thenReturn(saved);
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        AffectationDossierDTO result = affectationDossierService.affecter(1L, 7L);

        assertThat(result.getIdAffectation()).isEqualTo(42L);
        assertThat(result.getIdCommissaire()).isEqualTo(1L);
        assertThat(result.getDemande().getType()).isEqualTo("Creation");
        assertThat(result.getDemande().getSession().getIdSession()).isEqualTo(3L);
        verify(auditService).tracer(anyString(), anyString(), any(), anyString());
    }

    @Test
    void affecter_demandeSansTypeNiSession_toDtoOmitsOptionalFields() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(1L);
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(8L);
        AffectationDossier saved = new AffectationDossier();
        saved.setIdAffectation(43L);
        saved.setCommissaireExpert(commissaire);
        saved.setDemandeAccreditation(demande);

        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(commissaire));
        when(demandeAccreditationRepository.findById(8L)).thenReturn(Optional.of(demande));
        when(affectationDossierRepository.save(any(AffectationDossier.class))).thenReturn(saved);
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        AffectationDossierDTO result = affectationDossierService.affecter(1L, 8L);

        assertThat(result.getDemande().getType()).isNull();
        assertThat(result.getDemande().getSession()).isNull();
    }

    @Test
    void findByCommissaire_returnsMappedList() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(1L);
        AffectationDossier affectation = new AffectationDossier();
        affectation.setIdAffectation(1L);
        affectation.setCommissaireExpert(commissaire);
        affectation.setDemandeAccreditation(demandeAvecTypeEtSession());
        when(affectationDossierRepository.findByCommissaireExpertIdOrderByDateAffectationDesc(1L))
                .thenReturn(List.of(affectation));
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        assertThat(affectationDossierService.findByCommissaire(1L)).hasSize(1);
    }

    @Test
    void findMesAffectations_nullEmail_returnsAllAffectationsMapped() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(1L);
        AffectationDossier affectation = new AffectationDossier();
        affectation.setIdAffectation(1L);
        affectation.setCommissaireExpert(commissaire);
        affectation.setDemandeAccreditation(demandeAvecTypeEtSession());
        when(affectationDossierRepository.findAll()).thenReturn(List.of(affectation));
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        assertThat(affectationDossierService.findMesAffectations(null)).hasSize(1);
    }

    @Test
    void findMesAffectations_emptyEmail_returnsAllAffectationsMapped() {
        when(affectationDossierRepository.findAll()).thenReturn(List.of());

        assertThat(affectationDossierService.findMesAffectations("")).isEmpty();
    }

    @Test
    void findMesAffectations_knownEmail_delegatesToSelfViaUserId() {
        User user = new User();
        user.setId(5L);
        when(userRepository.findByEmail("commissaire@mesri.bf")).thenReturn(Optional.of(user));
        when(self.findByCommissaire(5L)).thenReturn(List.of(new AffectationDossierDTO()));

        List<AffectationDossierDTO> result = affectationDossierService.findMesAffectations("commissaire@mesri.bf");

        assertThat(result).hasSize(1);
        verify(self).findByCommissaire(5L);
    }

    @Test
    void findMesAffectations_unknownEmail_returnsEmptyList() {
        when(userRepository.findByEmail("inconnu@mesri.bf")).thenReturn(Optional.empty());

        assertThat(affectationDossierService.findMesAffectations("inconnu@mesri.bf")).isEmpty();
    }

    @Test
    void evaluer_nullAvis_throwsNullPointerException() {
        assertThatThrownBy(() -> affectationDossierService.evaluer(1L, null, "commentaire"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("avis");
    }

    @Test
    void evaluer_unknownAffectation_throwsResourceNotFoundException() {
        when(affectationDossierRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationDossierService.evaluer(1L, EAvis.FAVORABLE, "ok"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void evaluer_valid_updatesAffectationAndTracesAudit() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(1L);
        AffectationDossier affectation = new AffectationDossier();
        affectation.setIdAffectation(1L);
        affectation.setCommissaireExpert(commissaire);
        affectation.setDemandeAccreditation(demandeAvecTypeEtSession());
        when(affectationDossierRepository.findById(1L)).thenReturn(Optional.of(affectation));
        when(affectationDossierRepository.save(affectation)).thenReturn(affectation);
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        AffectationDossierDTO result = affectationDossierService.evaluer(1L, EAvis.DEFAVORABLE, "Motif du refus");

        assertThat(result.getAvis()).isEqualTo(EAvis.DEFAVORABLE);
        assertThat(result.getCommentaire()).isEqualTo("Motif du refus");
        verify(auditService).tracer(anyString(), anyString(), any(), anyString());
    }
}
