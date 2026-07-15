package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.FraisAnalyse;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.FraisAnalyseRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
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
class FraisAnalyseControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.FRAIS_ANALYSE;

    @Mock
    private FraisAnalyseRepository repository;

    @Mock
    private TypeDemandeRepository typeDemandeRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        FraisAnalyseController controller = new FraisAnalyseController(repository, typeDemandeRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void liste_retourne200EtListeMappee() throws Exception {
        FraisAnalyse f = new FraisAnalyse();
        f.setIdFraisAnalyse(1L);
        f.setMontant(BigDecimal.valueOf(50000));
        when(repository.findAll()).thenReturn(List.of(f));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idFraisAnalyse").value(1))
                .andExpect(jsonPath("$[0].montant").value(50000));
    }

    @Test
    void creer_champsRequisManquants_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Champs requis : montant, idTypeDemande"));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_typeDemandeInconnu_retourne400() throws Exception {
        when(typeDemandeRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"montant\":50000,\"idTypeDemande\":99}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Type de demande introuvable : 99"));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_avecDateEtOrigine_retourne201() throws Exception {
        TypeDemande td = new TypeDemande();
        td.setIdTypeDemande(1L);
        td.setLibelleTypeDemande("Creation");
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(td));
        when(repository.save(any(FraisAnalyse.class))).thenAnswer(invocation -> {
            FraisAnalyse f = invocation.getArgument(0);
            f.setIdFraisAnalyse(5L);
            return f;
        });

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"montant\":75000,\"idTypeDemande\":1,\"dateEntreeVigueur\":\"2026-01-01\",\"origineDiplome\":\"LOCAL\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idFraisAnalyse").value(5))
                .andExpect(jsonPath("$.origineDiplome").value("LOCAL"))
                .andExpect(jsonPath("$.libelleTypeDemande").value("Creation"));
    }

    @Test
    void creer_sansDateEntreeVigueur_utiliseAujourdhui() throws Exception {
        TypeDemande td = new TypeDemande();
        td.setIdTypeDemande(1L);
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(td));
        when(repository.save(any(FraisAnalyse.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LocalDate aujourdhui = LocalDate.now();

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"montant\":75000,\"idTypeDemande\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dateEntreeVigueur[0]").value(aujourdhui.getYear()))
                .andExpect(jsonPath("$.dateEntreeVigueur[1]").value(aujourdhui.getMonthValue()))
                .andExpect(jsonPath("$.dateEntreeVigueur[2]").value(aujourdhui.getDayOfMonth()));
    }

    @Test
    void supprimer_inexistant_retourne404() throws Exception {
        when(repository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete(BASE + "/99"))
                .andExpect(status().isNotFound());

        verify(repository, never()).deleteById(any());
    }

    @Test
    void supprimer_existant_retourne204() throws Exception {
        when(repository.existsById(1L)).thenReturn(true);

        mockMvc.perform(delete(BASE + "/1"))
                .andExpect(status().isNoContent());

        verify(repository).deleteById(1L);
    }
}
