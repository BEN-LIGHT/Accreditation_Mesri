package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.CritereEligibilite;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.CritereEligibiliteRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CritereEligibiliteControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.CRITERES_ELIGIBILITE;

    @Mock
    private CritereEligibiliteRepository repository;

    @Mock
    private TypeDemandeRepository typeDemandeRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CritereEligibiliteController controller = new CritereEligibiliteController(repository, typeDemandeRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void liste_retourne200EtListeMappee() throws Exception {
        CritereEligibilite c = new CritereEligibilite();
        c.setIdCritereEligibilite(1L);
        c.setLibelle("Piece A obligatoire");
        when(repository.findAll()).thenReturn(List.of(c));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].libelle").value("Piece A obligatoire"));
    }

    @Test
    void creer_libelleVide_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"libelle\":\"   \",\"idTypeDemande\":1,\"niveau\":\"OBLIGATOIRE\"}"))
                .andExpect(status().isBadRequest());

        verify(repository, never()).save(any());
    }

    @Test
    void creer_champsRequisManquants_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Champs requis : libelle, idTypeDemande, niveau"));
    }

    @Test
    void creer_typeDemandeInconnu_retourne400() throws Exception {
        when(typeDemandeRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"libelle\":\"Piece X\",\"idTypeDemande\":99,\"niveau\":\"OBLIGATOIRE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Type de demande introuvable : 99"));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_avecActifExplicitementFalseEtTypeCritere_retourne201() throws Exception {
        TypeDemande td = new TypeDemande();
        td.setIdTypeDemande(1L);
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(td));
        when(repository.save(any(CritereEligibilite.class))).thenAnswer(invocation -> {
            CritereEligibilite c = invocation.getArgument(0);
            c.setIdCritereEligibilite(2L);
            return c;
        });

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"libelle\":\"Piece X\",\"idTypeDemande\":1,\"niveau\":\"OBLIGATOIRE\","
                                + "\"actif\":false,\"typeCritere\":\"ADMINISTRATIF\",\"dateEntreeVigueur\":\"2026-01-01\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCritereEligibilite").value(2))
                .andExpect(jsonPath("$.actif").value(false))
                .andExpect(jsonPath("$.typeCritere").value("ADMINISTRATIF"));
    }

    @Test
    void creer_sansActifNiTypeCritere_defautActifTrue() throws Exception {
        TypeDemande td = new TypeDemande();
        td.setIdTypeDemande(1L);
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(td));
        when(repository.save(any(CritereEligibilite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"libelle\":\"Piece Y\",\"idTypeDemande\":1,\"niveau\":\"RECOMMANDE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.actif").value(true));
    }

    @Test
    void supprimer_inexistant_retourne404() throws Exception {
        when(repository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete(BASE + "/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void supprimer_existant_retourne204() throws Exception {
        when(repository.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(repository).deleteById(1L);
    }
}
