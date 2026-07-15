package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.DonneeDynamiqueTemplate;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.DonneeDynamiqueTemplateRepository;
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
class DonneeDynamiqueTemplateControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.CHAMPS_DYNAMIQUES;

    @Mock
    private DonneeDynamiqueTemplateRepository repository;

    @Mock
    private TypeDemandeRepository typeDemandeRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        DonneeDynamiqueTemplateController controller =
                new DonneeDynamiqueTemplateController(repository, typeDemandeRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void liste_sansParametre_retourneTousLesTemplates() throws Exception {
        DonneeDynamiqueTemplate t = new DonneeDynamiqueTemplate();
        t.setIdDonneeDynamiqueTemplate(1L);
        t.setIntitule("Nombre d'enseignants");
        when(repository.findAll()).thenReturn(List.of(t));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].intitule").value("Nombre d'enseignants"));

        verify(repository).findAll();
        verify(repository, never()).findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(any());
    }

    @Test
    void liste_avecIdTypeDemande_filtrePartype() throws Exception {
        DonneeDynamiqueTemplate t = new DonneeDynamiqueTemplate();
        t.setIdDonneeDynamiqueTemplate(1L);
        when(repository.findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(1L)).thenReturn(List.of(t));

        mockMvc.perform(get(BASE).param("idTypeDemande", "1"))
                .andExpect(status().isOk());

        verify(repository).findByTypeDemandeIdTypeDemandeOrderByOrdreAffichage(1L);
        verify(repository, never()).findAll();
    }

    @Test
    void creer_champsRequisManquants_retourne400() throws Exception {
        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Champs requis : idTypeDemande, typeDonnee, intitule"));
    }

    @Test
    void creer_typeDemandeInconnu_retourne400() throws Exception {
        when(typeDemandeRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"idTypeDemande\":99,\"typeDonnee\":\"TEXTE\",\"intitule\":\"Champ X\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Type de demande introuvable : 99"));

        verify(repository, never()).save(any());
    }

    @Test
    void creer_avecTousLesChampsOptionnels_retourne201() throws Exception {
        TypeDemande td = new TypeDemande();
        td.setIdTypeDemande(1L);
        td.setLibelleTypeDemande("Creation");
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(td));
        when(repository.save(any(DonneeDynamiqueTemplate.class))).thenAnswer(invocation -> {
            DonneeDynamiqueTemplate t = invocation.getArgument(0);
            t.setIdDonneeDynamiqueTemplate(3L);
            return t;
        });

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"idTypeDemande\":1,\"typeDonnee\":\"NOMBRE\",\"intitule\":\"Effectif\","
                                + "\"description\":\"desc\",\"obligatoire\":true,\"ordreAffichage\":2,"
                                + "\"semantique\":\"effectif\",\"nombreFichier\":3,\"peutAjouterDescription\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDonneeDynamiqueTemplate").value(3))
                .andExpect(jsonPath("$.obligatoire").value(true))
                .andExpect(jsonPath("$.ordreAffichage").value(2))
                .andExpect(jsonPath("$.nombreFichier").value(3))
                .andExpect(jsonPath("$.peutAjouterDescription").value(true))
                .andExpect(jsonPath("$.libelleTypeDemande").value("Creation"));
    }

    @Test
    void creer_sansChampsOptionnels_utiliseLesDefauts() throws Exception {
        TypeDemande td = new TypeDemande();
        td.setIdTypeDemande(1L);
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(td));
        when(repository.save(any(DonneeDynamiqueTemplate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post(BASE)
                        .contentType("application/json")
                        .content("{\"idTypeDemande\":1,\"typeDonnee\":\"TEXTE\",\"intitule\":\"Champ Y\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.obligatoire").value(false))
                .andExpect(jsonPath("$.ordreAffichage").value(0))
                .andExpect(jsonPath("$.nombreFichier").doesNotExist())
                .andExpect(jsonPath("$.peutAjouterDescription").value(false));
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
