package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.dto.TableauDeBordDTO;
import univ.gov.campusfaso.dgri_accreditation.service.TableauDeBordService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TableauDeBordControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.TABLEAU_DE_BORD;

    @Mock
    private TableauDeBordService tableauDeBordService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        TableauDeBordController controller = new TableauDeBordController(tableauDeBordService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void obtenir_retourne200EtTableauDeBord() throws Exception {
        TableauDeBordDTO dto = new TableauDeBordDTO();
        dto.setPortee("TOUTES_LES_DEMANDES");
        dto.setTotal(5);
        when(tableauDeBordService.obtenirTableauDeBord()).thenReturn(dto);

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.portee").value("TOUTES_LES_DEMANDES"))
                .andExpect(jsonPath("$.total").value(5));

        verify(tableauDeBordService).obtenirTableauDeBord();
    }
}
