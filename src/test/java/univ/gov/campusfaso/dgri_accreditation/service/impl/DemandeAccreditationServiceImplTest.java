package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;
import univ.gov.campusfaso.dgri_accreditation.dto.CreateDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeResumeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.SessionAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeRechercheDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.UserDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.AffectationDossier;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.SessionAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.entities.User;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.AffectationDossierRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PaiementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.UserRepository;
import univ.gov.campusfaso.dgri_accreditation.service.DocumentService;
import univ.gov.campusfaso.dgri_accreditation.service.EtablissementService;
import univ.gov.campusfaso.dgri_accreditation.service.PromoteurService;
import univ.gov.campusfaso.dgri_accreditation.service.SessionAccreditationService;
import univ.gov.campusfaso.dgri_accreditation.service.TypeDemandeService;
import univ.gov.campusfaso.dgri_accreditation.service.TypeEtablissementService;
import univ.gov.campusfaso.dgri_accreditation.service.TypeRechercheService;
import univ.gov.campusfaso.dgri_accreditation.service.UserService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemandeAccreditationServiceImplTest {

    @Mock
    private DemandeAccreditationRepository demandeAccreditationRepository;
    @Mock
    private TypeDemandeRepository typeDemandeRepository;
    @Mock
    private PromoteurRepository promoteurRepository;
    @Mock
    private EtablissementRepository etablissementRepository;
    @Mock
    private Mapper mapper;
    @Mock
    private DateFormatter dateFormatter;
    @Mock
    private PromoteurService promoteurService;
    @Mock
    private EtablissementService etablissementService;
    @Mock
    private DocumentService documentService;
    @Mock
    private TypeRechercheService typeRechercheService;
    @Mock
    private TypeDemandeService typeDemandeService;
    @Mock
    private TypeEtablissementService typeEtablissementService;
    @Mock
    private SessionAccreditationService sessionAccreditationService;
    @Mock
    private UserService userService;
    @Mock
    private PaiementRepository paiementRepository;
    @Mock
    private AffectationDossierRepository affectationDossierRepository;
    @Mock
    private UserRepository userRepository;

    private DemandeAccreditationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DemandeAccreditationServiceImpl(demandeAccreditationRepository, typeDemandeRepository,
                promoteurRepository, etablissementRepository, mapper, dateFormatter, promoteurService,
                etablissementService, documentService, typeRechercheService, typeDemandeService,
                typeEtablissementService, sessionAccreditationService, userService, paiementRepository,
                affectationDossierRepository, userRepository);
        ReflectionTestUtils.setField(service, "uploadDir", "/demandes");
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authentifier(String principal, String... roles) {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(principal, null, roles));
    }

    private DemandeAccreditation demande(Long id) {
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(id);
        return d;
    }

    private void stubMappingBasique() {
        when(mapper.map(any(DemandeAccreditation.class), eq(DemandeAccreditationDTO.class)))
                .thenReturn(new DemandeAccreditationDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");
    }

    // ------------------------------------------------------------------
    // findAll (visibilite par role)
    // ------------------------------------------------------------------

    @Test
    void findAll_promoteurAvecEmail_neVoitQueSesDemandes() {
        authentifier("promo@bf.bf", "ROLE_PROMOTEUR");
        when(demandeAccreditationRepository.findByPromoteur_Email("promo@bf.bf"))
                .thenReturn(List.of(demande(1L)));
        stubMappingBasique();

        List<DemandeAccreditationDTO> resultat = service.findAll();

        assertThat(resultat).hasSize(1);
        verify(demandeAccreditationRepository, never()).findAll();
    }

    @Test
    void findAll_promoteurSansEmail_retourneListeVide() {
        authentifier("", "ROLE_PROMOTEUR");

        List<DemandeAccreditationDTO> resultat = service.findAll();

        assertThat(resultat).isEmpty();
        verify(demandeAccreditationRepository, never()).findByPromoteur_Email(any());
        verify(demandeAccreditationRepository, never()).findAll();
    }

    @Test
    void findAll_commissaireAvecEmailEtUserTrouve_delegueParAffectations() {
        authentifier("comm@bf.bf", "ROLE_COMMISSAIRE_EXPERT");
        User user = new User();
        user.setId(42L);
        when(userRepository.findByEmail("comm@bf.bf")).thenReturn(Optional.of(user));
        AffectationDossier affectation = new AffectationDossier();
        affectation.setDemandeAccreditation(demande(3L));
        when(affectationDossierRepository.findByCommissaireExpertIdOrderByDateAffectationDesc(42L))
                .thenReturn(List.of(affectation));
        stubMappingBasique();

        List<DemandeAccreditationDTO> resultat = service.findAll();

        assertThat(resultat).hasSize(1);
        verify(demandeAccreditationRepository, never()).findAll();
    }

    @Test
    void findAll_commissaireUserIntrouvable_retourneListeVide() {
        authentifier("comm@bf.bf", "ROLE_COMMISSAIRE_EXPERT");
        when(userRepository.findByEmail("comm@bf.bf")).thenReturn(Optional.empty());

        List<DemandeAccreditationDTO> resultat = service.findAll();

        assertThat(resultat).isEmpty();
    }

    @Test
    void findAll_agentInstructeur_voitToutesLesDemandes() {
        authentifier("agent1", "ROLE_AGENT_INSTRUCTEUR");
        when(demandeAccreditationRepository.findAll()).thenReturn(List.of(demande(1L), demande(2L)));
        stubMappingBasique();

        assertThat(service.findAll()).hasSize(2);
    }

    @Test
    void findAll_sansAuthentification_voitToutesLesDemandes() {
        SecurityContextHolder.clearContext();
        when(demandeAccreditationRepository.findAll()).thenReturn(List.of(demande(1L)));
        stubMappingBasique();

        assertThat(service.findAll()).hasSize(1);
    }

    @Test
    void findAll_promoteurEtAdmin_prioriteAuPerimetreOuvert() {
        authentifier("x", "ROLE_PROMOTEUR", "ROLE_ADMIN");
        when(demandeAccreditationRepository.findAll()).thenReturn(List.of(demande(1L)));
        stubMappingBasique();

        assertThat(service.findAll()).hasSize(1);
        verify(demandeAccreditationRepository, never()).findByPromoteur_Email(any());
    }

    // ------------------------------------------------------------------
    // findById / verifierAccesDemande
    // ------------------------------------------------------------------

    @Test
    void findById_demandeInconnue_lanceResourceNotFoundException() {
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findById_promoteurProprietaire_accesAutorise() {
        DemandeAccreditation d = demande(1L);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail("promo@bf.bf");
        d.setPromoteur(promoteur);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        authentifier("promo@bf.bf", "ROLE_PROMOTEUR");
        stubMappingBasique();

        assertThat(service.findById(1L)).isNotNull();
    }

    @Test
    void findById_promoteurNonProprietaire_accesRefuse() {
        DemandeAccreditation d = demande(1L);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail("autre@bf.bf");
        d.setPromoteur(promoteur);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        authentifier("promo@bf.bf", "ROLE_PROMOTEUR");

        assertThatThrownBy(() -> service.findById(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findById_commissaireAvecAffectation_accesAutorise() {
        DemandeAccreditation d = demande(1L);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        authentifier("comm@bf.bf", "ROLE_COMMISSAIRE_EXPERT");
        User user = new User();
        user.setId(9L);
        when(userRepository.findByEmail("comm@bf.bf")).thenReturn(Optional.of(user));
        AffectationDossier affectation = new AffectationDossier();
        affectation.setDemandeAccreditation(d);
        when(affectationDossierRepository.findByCommissaireExpertIdOrderByDateAffectationDesc(9L))
                .thenReturn(List.of(affectation));
        stubMappingBasique();

        assertThat(service.findById(1L)).isNotNull();
    }

    @Test
    void findById_commissaireSansAffectation_accesRefuse() {
        DemandeAccreditation d = demande(1L);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        authentifier("comm@bf.bf", "ROLE_COMMISSAIRE_EXPERT");
        when(userRepository.findByEmail("comm@bf.bf")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findById_agent_accesOuvert() {
        DemandeAccreditation d = demande(1L);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        authentifier("agent1", "ROLE_AGENT_INSTRUCTEUR");
        stubMappingBasique();

        assertThat(service.findById(1L)).isNotNull();
    }

    @Test
    void findById_sansAuthentification_accesOuvert() {
        DemandeAccreditation d = demande(1L);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        SecurityContextHolder.clearContext();
        stubMappingBasique();

        assertThat(service.findById(1L)).isNotNull();
    }

    @Test
    void findById_avecPrincipalJwt_litEmailDepuisLeClaim() {
        DemandeAccreditation d = demande(1L);
        Promoteur promoteur = new Promoteur();
        promoteur.setEmail("jwt@bf.bf");
        d.setPromoteur(promoteur);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("email", "jwt@bf.bf").build();
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(jwt, null, "ROLE_PROMOTEUR"));
        stubMappingBasique();

        assertThat(service.findById(1L)).isNotNull();
    }

    // ------------------------------------------------------------------
    // createSimple
    // ------------------------------------------------------------------

    private DemandeAccreditationDTO dtoComplet() {
        DemandeAccreditationDTO dto = new DemandeAccreditationDTO();
        TypeDemandeDTO type = new TypeDemandeDTO();
        type.setIdTypeDemande(1L);
        dto.setTypeDemande(type);
        PromoteurDTO promoteur = new PromoteurDTO();
        promoteur.setIdPromoteur(2L);
        dto.setPromoteur(promoteur);
        EtablissementDTO etablissement = new EtablissementDTO();
        etablissement.setIdEtablissement(3L);
        dto.setEtablissement(etablissement);
        return dto;
    }

    @Test
    void createSimple_dtoNull_lanceDtoNullException() {
        assertThatThrownBy(() -> service.createSimple(null)).isInstanceOf(DtoNullException.class);
    }

    @Test
    void createSimple_typeDemandeInconnu_lanceResourceNotFoundException() {
        DemandeAccreditationDTO dto = dtoComplet();
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createSimple(dto)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createSimple_promoteurInconnu_lanceResourceNotFoundException() {
        DemandeAccreditationDTO dto = dtoComplet();
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(new TypeDemande()));
        when(promoteurRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createSimple(dto)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createSimple_etablissementInconnu_lanceResourceNotFoundException() {
        DemandeAccreditationDTO dto = dtoComplet();
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(new TypeDemande()));
        when(promoteurRepository.findById(2L)).thenReturn(Optional.of(new Promoteur()));
        when(etablissementRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createSimple(dto)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createSimple_toutTrouve_creeEtRetourneDto() {
        DemandeAccreditationDTO dto = dtoComplet();
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(new TypeDemande()));
        when(promoteurRepository.findById(2L)).thenReturn(Optional.of(new Promoteur()));
        when(etablissementRepository.findById(3L)).thenReturn(Optional.of(new Etablissement()));
        DemandeAccreditation mappee = demande(null);
        when(mapper.map(dto, DemandeAccreditation.class)).thenReturn(mappee);
        DemandeAccreditation sauvee = demande(10L);
        when(demandeAccreditationRepository.save(mappee)).thenReturn(sauvee);
        stubMappingBasique();

        DemandeAccreditationDTO resultat = service.createSimple(dto);

        assertThat(resultat).isNotNull();
        verify(demandeAccreditationRepository).save(mappee);
    }

    // ------------------------------------------------------------------
    // update
    // ------------------------------------------------------------------

    @Test
    void update_demandeInexistante_lanceResourceNotFoundException() {
        when(demandeAccreditationRepository.existsById(1L)).thenReturn(false);
        DemandeAccreditationDTO dto = new DemandeAccreditationDTO();

        assertThatThrownBy(() -> service.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idNull_lanceNullPointerException() {
        when(demandeAccreditationRepository.existsById(1L)).thenReturn(true);
        DemandeAccreditationDTO dto = new DemandeAccreditationDTO();

        assertThatThrownBy(() -> service.update(1L, dto))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void update_idDifferent_lanceResourceNotFoundException() {
        when(demandeAccreditationRepository.existsById(1L)).thenReturn(true);
        DemandeAccreditationDTO dto = new DemandeAccreditationDTO();
        dto.setIdDemandeAccreditation(2L);

        assertThatThrownBy(() -> service.update(1L, dto)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idCorrespondant_metAJourEtRetourneDto() {
        when(demandeAccreditationRepository.existsById(1L)).thenReturn(true);
        DemandeAccreditationDTO dto = new DemandeAccreditationDTO();
        dto.setIdDemandeAccreditation(1L);
        DemandeAccreditation mappee = demande(1L);
        when(mapper.map(dto, DemandeAccreditation.class)).thenReturn(mappee);
        when(demandeAccreditationRepository.save(mappee)).thenReturn(mappee);
        stubMappingBasique();

        DemandeAccreditationDTO resultat = service.update(1L, dto);

        assertThat(resultat).isNotNull();
    }

    // ------------------------------------------------------------------
    // delete
    // ------------------------------------------------------------------

    @Test
    void delete_demandeInconnue_lanceResourceNotFoundException() {
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_demandeTrouvee_desactive() {
        DemandeAccreditation d = demande(1L);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));
        when(demandeAccreditationRepository.save(any(DemandeAccreditation.class))).thenAnswer(inv -> inv.getArgument(0));

        service.delete(1L);

        assertThat(d.getStatut().getIdStatut())
                .isEqualTo(univ.gov.campusfaso.dgri_accreditation.enums.EStatut.INACTIF);
        assertThat(d.getLastModifiedDate()).isNotNull();
    }

    // ------------------------------------------------------------------
    // findAutresDossiersDuPromoteur / toResume
    // ------------------------------------------------------------------

    @Test
    void findAutresDossiersDuPromoteur_demandeInconnue_lanceResourceNotFoundException() {
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findAutresDossiersDuPromoteur(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findAutresDossiersDuPromoteur_avecTypeEtSession_mappeLesDeux() {
        DemandeAccreditation d = demande(1L);
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(5L);
        d.setPromoteur(promoteur);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));

        DemandeAccreditation autre = demande(2L);
        autre.setLibelleDemande("Renouvellement");
        TypeDemande type = new TypeDemande();
        type.setLibelleTypeDemande("Renouvellement accreditation");
        autre.setTypeDemande(type);
        SessionAccreditation session = new SessionAccreditation();
        session.setIdSession(7L);
        session.setLibelleSession("Session 2026");
        autre.setSessionAccreditation(session);
        when(demandeAccreditationRepository.findByPromoteur_IdPromoteurAndIdDemandeAccreditationNot(5L, 1L))
                .thenReturn(List.of(autre));
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        List<DemandeResumeDTO> resultat = service.findAutresDossiersDuPromoteur(1L);

        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).getType()).isEqualTo("Renouvellement accreditation");
        assertThat(resultat.get(0).getSession().getLibelleSession()).isEqualTo("Session 2026");
    }

    @Test
    void findAutresDossiersDuPromoteur_sansTypeNiSession_neRenseignePasCesChamps() {
        DemandeAccreditation d = demande(1L);
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(5L);
        d.setPromoteur(promoteur);
        when(demandeAccreditationRepository.findById(1L)).thenReturn(Optional.of(d));

        DemandeAccreditation autre = demande(2L);
        when(demandeAccreditationRepository.findByPromoteur_IdPromoteurAndIdDemandeAccreditationNot(5L, 1L))
                .thenReturn(List.of(autre));
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        List<DemandeResumeDTO> resultat = service.findAutresDossiersDuPromoteur(1L);

        assertThat(resultat).hasSize(1);
        assertThat(resultat.get(0).getType()).isNull();
        assertThat(resultat.get(0).getSession()).isNull();
    }

    // ------------------------------------------------------------------
    // createDemandeAccreditation (orchestration)
    // ------------------------------------------------------------------

    @Test
    void createDemandeAccreditation_dtoNull_lanceDtoNullException() {
        org.springframework.web.multipart.MultipartFile[] fichiers = new org.springframework.web.multipart.MultipartFile[0];
        java.util.Map<String, String> metadata = java.util.Map.of();
        HttpServletRequest request = org.mockito.Mockito.mock(HttpServletRequest.class);

        assertThatThrownBy(() -> service.createDemandeAccreditation(null, fichiers, metadata, request))
                .isInstanceOf(DtoNullException.class);
    }

    @Test
    void createDemandeAccreditation_cheminNominal_orchestreTousLesServicesEtRetourneCreationOk() throws Exception {
        CreateDemandeDTO createDto = new CreateDemandeDTO();
        createDto.setIdTypeDemandeAccreditation(1L);
        createDto.setIdTypeEtablissement(2L);
        createDto.setIdTypeRecherche(3L);
        createDto.setLibelleDemande("Ma demande");
        createDto.setStatutDemande(EStatutDemande.SOUMISE);
        createDto.setNomEtablissement("ISIG");

        TypeDemandeDTO typeDemandeTrouve = new TypeDemandeDTO();
        typeDemandeTrouve.setIdTypeDemande(1L);
        when(typeDemandeService.findById(1L)).thenReturn(typeDemandeTrouve);
        when(typeEtablissementService.findById(2L)).thenReturn(new TypeEtablissementDTO());
        when(typeRechercheService.findById(3L)).thenReturn(new TypeRechercheDTO());

        PromoteurDTO promoteurMappe = new PromoteurDTO();
        when(mapper.map(createDto, PromoteurDTO.class)).thenReturn(promoteurMappe);
        PromoteurDTO promoteurCree = new PromoteurDTO();
        promoteurCree.setIdPromoteur(9L);
        when(promoteurService.create(promoteurMappe)).thenReturn(promoteurCree);

        EtablissementDTO etablissementMappe = new EtablissementDTO();
        when(mapper.map(createDto, EtablissementDTO.class)).thenReturn(etablissementMappe);
        EtablissementDTO etablissementCree = new EtablissementDTO();
        etablissementCree.setIdEtablissement(8L);
        etablissementCree.setNomEtablissement("ISIG");
        when(etablissementService.create(etablissementMappe)).thenReturn(etablissementCree);

        when(sessionAccreditationService.getLatestSession()).thenReturn(new SessionAccreditationDTO());

        // createSimple() est appele en interne (auto-invocation, pas de proxy) :
        // on mocke ses propres dependances pour qu'il s'execute reellement.
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(new TypeDemande()));
        when(promoteurRepository.findById(9L)).thenReturn(Optional.of(new Promoteur()));
        when(etablissementRepository.findById(8L)).thenReturn(Optional.of(new Etablissement()));
        DemandeAccreditation demandeMappee = demande(null);
        when(mapper.map(any(DemandeAccreditationDTO.class), eq(DemandeAccreditation.class))).thenReturn(demandeMappee);
        DemandeAccreditation demandeSauvee = demande(20L);
        when(demandeAccreditationRepository.save(demandeMappee)).thenReturn(demandeSauvee);
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");
        // demandeAccreditationDTO issue de mapToDTO(demandeSauvee) est un DTO "vide" (mocke) :
        // son etablissement est donc null, d'ou le contournement ci-dessous pour idTypeDemande.
        when(mapper.map(any(DemandeAccreditation.class), eq(DemandeAccreditationDTO.class)))
                .thenAnswer(inv -> {
                    DemandeAccreditationDTO out = new DemandeAccreditationDTO();
                    out.setEtablissement(etablissementCree);
                    return out;
                });

        HttpServletRequest request = org.mockito.Mockito.mock(HttpServletRequest.class);
        when(request.getAttribute("username")).thenReturn("jdoe");
        when(request.getAttribute("email")).thenReturn("jdoe@bf.bf");
        when(request.getAttribute("nom")).thenReturn("Doe");
        when(request.getAttribute("prenom")).thenReturn("John");

        UserDTO userCree = new UserDTO();
        userCree.setId(99L);
        when(userService.create(any(UserDTO.class))).thenReturn(userCree);

        org.springframework.web.multipart.MultipartFile[] fichiers = new org.springframework.web.multipart.MultipartFile[0];
        java.util.Map<String, String> metadata = java.util.Map.of();
        when(documentService.saveDocument(any(), eq(fichiers), eq(metadata), anyString())).thenReturn(List.of());

        String resultat = service.createDemandeAccreditation(createDto, fichiers, metadata, request);

        assertThat(resultat).isEqualTo("Creation Ok");
        verify(userService).create(any(UserDTO.class));
        verify(documentService).saveDocument(any(), eq(fichiers), eq(metadata), anyString());
    }

    // ------------------------------------------------------------------
    // mapToDTO(null) — branche inaccessible via l'API publique, testee par reflexion
    // ------------------------------------------------------------------

    @Test
    void mapToDTO_demandeNull_retourneDtoVideSansAppelerLeMapper() throws Exception {
        Method mapToDTO = DemandeAccreditationServiceImpl.class.getDeclaredMethod("mapToDTO", DemandeAccreditation.class);
        mapToDTO.setAccessible(true);

        DemandeAccreditationDTO resultat = (DemandeAccreditationDTO) mapToDTO.invoke(service, (DemandeAccreditation) null);

        assertThat(resultat).isEqualTo(new DemandeAccreditationDTO());
        verify(mapper, never()).map(any(), eq(DemandeAccreditationDTO.class));
        verify(paiementRepository, never()).existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(any(), any());
    }
}
