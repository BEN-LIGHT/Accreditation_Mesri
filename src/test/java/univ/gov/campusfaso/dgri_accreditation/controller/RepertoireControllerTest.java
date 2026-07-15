package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.service.RepertoireService;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RepertoireControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.REPERTOIRE;

    @Mock
    private RepertoireService repertoireService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        RepertoireController controller = new RepertoireController(repertoireService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private Etablissement unEtablissement() {
        Etablissement e = new Etablissement();
        e.setIdEtablissement(1L);
        e.setNomEtablissement("ISIG");
        e.setRegion("Centre");
        return e;
    }

    @Test
    void lister_sansRegion_delegueAListerAccredites() throws Exception {
        when(repertoireService.listerAccredites()).thenReturn(List.of(unEtablissement()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomEtablissement").value("ISIG"));

        verify(repertoireService).listerAccredites();
        verify(repertoireService, never()).listerAccreditesParRegion(anyString());
    }

    @Test
    void lister_avecRegion_delegueAListerAccreditesParRegion() throws Exception {
        when(repertoireService.listerAccreditesParRegion("Centre")).thenReturn(List.of(unEtablissement()));

        mockMvc.perform(get(BASE).param("region", "Centre"))
                .andExpect(status().isOk());

        verify(repertoireService).listerAccreditesParRegion("Centre");
        verify(repertoireService, never()).listerAccredites();
    }

    @Test
    void exportCsv_retourneOctetsCsvAvecContentDisposition() throws Exception {
        when(repertoireService.exporterCsv()).thenReturn("nom;sigle\nISIG;ISIG\n");

        mockMvc.perform(get(BASE + "/export.csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=repertoire.csv"));
    }

    @Test
    void exportExcel_retourneOctetsXlsxAvecContentDisposition() throws Exception {
        when(repertoireService.exporterExcel()).thenReturn(new byte[]{1, 2, 3});

        mockMvc.perform(get(BASE + "/export.xlsx"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=repertoire.xlsx"));
    }
}
