package univ.gov.campusfaso.dgri_accreditation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.FraisAnalyse;
import univ.gov.campusfaso.dgri_accreditation.entities.HistoriquePaiement;
import univ.gov.campusfaso.dgri_accreditation.entities.Paiement;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.EModePaiement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutPaiement;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.FraisAnalyseRepository;
import univ.gov.campusfaso.dgri_accreditation.service.paiement.FasoArzekaClient;
import univ.gov.campusfaso.dgri_accreditation.service.paiement.PaiementService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PaiementControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.PAIEMENTS;

    @Mock
    private PaiementService paiementService;

    @Mock
    private DemandeAccreditationRepository demandeRepository;

    @Mock
    private FraisAnalyseRepository fraisAnalyseRepository;

    @Mock
    private FasoArzekaClient fasoArzekaClient;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        PaiementController controller = new PaiementController(
                paiementService, demandeRepository, fraisAnalyseRepository, fasoArzekaClient, objectMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private DemandeAccreditation demandeAvecType(Long idDemande, Long idType) {
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(idDemande);
        TypeDemande type = new TypeDemande();
        type.setIdTypeDemande(idType);
        type.setLibelleTypeDemande("Creation");
        demande.setTypeDemande(type);
        return demande;
    }

    @Test
    void montant_demandeInconnue_retourne404() throws Exception {
        when(demandeRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/montant").param("idDemande", "99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void montant_demandeConnueAvecTarif_retourne200() throws Exception {
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(demandeAvecType(1L, 2L)));
        FraisAnalyse frais = new FraisAnalyse();
        frais.setMontant(BigDecimal.valueOf(50000));
        when(fraisAnalyseRepository.findTopByTypeDemandeIdTypeDemandeAndDateEntreeVigueurLessThanEqualOrderByDateEntreeVigueurDesc(
                org.mockito.ArgumentMatchers.eq(2L), any(LocalDate.class))).thenReturn(Optional.of(frais));

        mockMvc.perform(get(BASE + "/montant").param("idDemande", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montant").value(50000))
                .andExpect(jsonPath("$.libelleTypeDemande").value("Creation"));
    }

    @Test
    void montant_demandeConnueSansTarif_retourneMontantNull() throws Exception {
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(demandeAvecType(1L, 2L)));
        when(fraisAnalyseRepository.findTopByTypeDemandeIdTypeDemandeAndDateEntreeVigueurLessThanEqualOrderByDateEntreeVigueurDesc(
                org.mockito.ArgumentMatchers.eq(2L), any(LocalDate.class))).thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/montant").param("idDemande", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montant").doesNotExist());
    }

    @Test
    void initier_demandeInconnue_retourne404() throws Exception {
        when(demandeRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post(BASE + "/initier")
                        .param("idDemande", "99")
                        .param("mode", "MOBILE_MONEY"))
                .andExpect(status().isNotFound());
    }

    @Test
    void initier_demandeConnue_retourne200() throws Exception {
        DemandeAccreditation demande = demandeAvecType(1L, 2L);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(demande));
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(5L);
        paiement.setReferenceExterne("MOCK-XYZ");
        paiement.setStatutPaiement(EStatutPaiement.EN_ATTENTE);
        when(paiementService.initierPaiement(demande, EModePaiement.MOBILE_MONEY)).thenReturn(paiement);

        mockMvc.perform(post(BASE + "/initier")
                        .param("idDemande", "1")
                        .param("mode", "MOBILE_MONEY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPaiement").value(5))
                .andExpect(jsonPath("$.reference").value("MOCK-XYZ"));
    }

    @Test
    void callback_signatureInvalide_retourne401() throws Exception {
        when(fasoArzekaClient.callbackEstAuthentique(any(), any())).thenReturn(false);

        mockMvc.perform(post(BASE + "/callback").param("reference", "REF-1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void callback_referenceAbsenteEnParamEtCorps_retourne400() throws Exception {
        when(fasoArzekaClient.callbackEstAuthentique(any(), any())).thenReturn(true);

        mockMvc.perform(post(BASE + "/callback"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void callback_referenceEnQueryParam_retourne200() throws Exception {
        when(fasoArzekaClient.callbackEstAuthentique(any(), any())).thenReturn(true);
        Paiement paiement = new Paiement();
        paiement.setStatutPaiement(EStatutPaiement.VALIDE);
        when(paiementService.confirmerPaiement("REF-1")).thenReturn(paiement);

        mockMvc.perform(post(BASE + "/callback").param("reference", "REF-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutPaiement").value("VALIDE"));
    }

    @Test
    void callback_referenceDansCorpsJson_retourne200() throws Exception {
        when(fasoArzekaClient.callbackEstAuthentique(any(), any())).thenReturn(true);
        Paiement paiement = new Paiement();
        paiement.setStatutPaiement(EStatutPaiement.VALIDE);
        when(paiementService.confirmerPaiement("REF-JSON")).thenReturn(paiement);

        mockMvc.perform(post(BASE + "/callback")
                        .contentType("application/json")
                        .content("{\"reference\":\"REF-JSON\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reference").value("REF-JSON"));
    }

    @Test
    void callback_corpsJsonIllisible_retourne400() throws Exception {
        when(fasoArzekaClient.callbackEstAuthentique(any(), any())).thenReturn(true);

        mockMvc.perform(post(BASE + "/callback")
                        .contentType("application/json")
                        .content("texte non json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statut_retourne200() throws Exception {
        when(paiementService.statutPourDemande(1L)).thenReturn(EStatutPaiement.VALIDE);

        mockMvc.perform(get(BASE + "/statut").param("idDemande", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statutPaiement").value("VALIDE"));
    }

    @Test
    void historique_retourne200AvecListeMappee() throws Exception {
        HistoriquePaiement h = new HistoriquePaiement();
        h.setAncienStatut(EStatutPaiement.EN_ATTENTE);
        h.setNouveauStatut(EStatutPaiement.VALIDE);
        h.setCommentaire("Confirme");
        when(paiementService.obtenirHistorique(1L)).thenReturn(List.of(h));

        mockMvc.perform(get(BASE + "/1/historique"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nouveauStatut").value("VALIDE"))
                .andExpect(jsonPath("$[0].commentaire").value("Confirme"));
    }

    @Test
    void simuler_demandeInconnue_retourne404() throws Exception {
        when(demandeRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post(BASE + "/simuler")
                        .param("idDemande", "99")
                        .param("mode", "MOBILE_MONEY"))
                .andExpect(status().isNotFound());
    }

    @Test
    void simuler_demandeConnue_retourne200() throws Exception {
        DemandeAccreditation demande = demandeAvecType(1L, 2L);
        when(demandeRepository.findById(1L)).thenReturn(Optional.of(demande));
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(7L);
        paiement.setStatutPaiement(EStatutPaiement.VALIDE);
        paiement.setModePaiement(EModePaiement.MOBILE_MONEY);
        when(paiementService.simulerValidation(1L, EModePaiement.MOBILE_MONEY)).thenReturn(paiement);

        mockMvc.perform(post(BASE + "/simuler")
                        .param("idDemande", "1")
                        .param("mode", "MOBILE_MONEY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPaiement").value(7))
                .andExpect(jsonPath("$.statutPaiement").value("VALIDE"));
    }
}
