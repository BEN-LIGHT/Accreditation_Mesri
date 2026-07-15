package univ.gov.campusfaso.dgri_accreditation.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import univ.gov.campusfaso.dgri_accreditation.config.EndpointConfig;
import univ.gov.campusfaso.dgri_accreditation.entities.Arrete;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.repositories.ArreteRepository;
import univ.gov.campusfaso.dgri_accreditation.service.ArreteService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ArreteControllerTest {

    private static final String BASE = EndpointConfig.URI_PREFIX + EndpointConfig.ARRETES;

    @Mock
    private ArreteRepository arreteRepository;

    @Mock
    private ArreteService arreteService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ArreteController controller = new ArreteController(arreteRepository, arreteService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private static Arrete unArrete(String cheminPdf) {
        Arrete a = new Arrete();
        a.setNumeroArrete("BUR-RES-2026-0001");
        a.setDateSignature(LocalDate.of(2026, 1, 1));
        a.setDateExpiration(LocalDate.of(2031, 1, 1));
        a.setCheminPdf(cheminPdf);
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(1L);
        Etablissement etab = new Etablissement();
        etab.setNomEtablissement("ISIG");
        demande.setEtablissement(etab);
        Promoteur promoteur = new Promoteur();
        promoteur.setNomPromoteur("Ouedraogo");
        promoteur.setPrenomPromoteur("Paul");
        demande.setPromoteur(promoteur);
        a.setDemandeAccreditation(demande);
        return a;
    }

    private static Stream<Arguments> casPdfIntrouvable() {
        return Stream.of(
                Arguments.of("numero inconnu", "INCONNU", Optional.empty()),
                Arguments.of("fichier absent du disque", "BUR-RES-2026-0001",
                        Optional.of(unArrete("/chemin/inexistant/arrete.pdf"))));
    }

    @ParameterizedTest(name = "telechargerPdf : {0} -> 404")
    @MethodSource("casPdfIntrouvable")
    void telechargerPdf_pdfIntrouvable_retourne404(String nomCas, String numero, Optional<Arrete> arreteTrouve) throws Exception {
        when(arreteRepository.findByNumeroArrete(numero)).thenReturn(arreteTrouve);

        mockMvc.perform(get(BASE + "/" + numero + "/pdf"))
                .andExpect(status().isNotFound());
    }

    @Test
    void telechargerPdf_fichierExistant_retourneOctetsAvecContentDisposition(@org.junit.jupiter.api.io.TempDir Path tempDir) throws Exception {
        Path pdf = tempDir.resolve("arrete.pdf");
        Files.write(pdf, "contenu-pdf-simule".getBytes());
        when(arreteRepository.findByNumeroArrete("BUR-RES-2026-0001"))
                .thenReturn(Optional.of(unArrete(pdf.toString())));

        mockMvc.perform(get(BASE + "/BUR-RES-2026-0001/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=arrete-BUR-RES-2026-0001.pdf"));
    }

    @Test
    void telechargerPdf_cheminEstUnDossier_lanceIllegalStateException(@org.junit.jupiter.api.io.TempDir Path tempDir) {
        // Files.readAllBytes() sur un repertoire declenche une IOException,
        // encapsulee par le controller en IllegalStateException.
        when(arreteRepository.findByNumeroArrete("BUR-RES-2026-0001"))
                .thenReturn(Optional.of(unArrete(tempDir.toString())));

        assertThatThrownBy(() -> mockMvc.perform(get(BASE + "/BUR-RES-2026-0001/pdf")))
                .hasCauseInstanceOf(IllegalStateException.class);
    }

    @Test
    void verifier_numeroInconnu_retourne404() throws Exception {
        when(arreteRepository.findByNumeroArrete("INCONNU")).thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/verifier/INCONNU"))
                .andExpect(status().isNotFound());
    }

    @Test
    void verifier_numeroConnu_retourne200AvecResume() throws Exception {
        when(arreteRepository.findByNumeroArrete("BUR-RES-2026-0001"))
                .thenReturn(Optional.of(unArrete("/x/y.pdf")));

        mockMvc.perform(get(BASE + "/verifier/BUR-RES-2026-0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("BUR-RES-2026-0001"))
                .andExpect(jsonPath("$.etablissement").value("ISIG"));
    }

    @Test
    void renouveler_numeroInconnu_retourne404() throws Exception {
        when(arreteService.renouvelerAccreditation("INCONNU"))
                .thenThrow(new IllegalArgumentException("Aucun arrete trouve"));

        mockMvc.perform(post(BASE + "/INCONNU/renouveler"))
                .andExpect(status().isNotFound());
    }

    @Test
    void renouveler_numeroConnu_retourne200() throws Exception {
        when(arreteService.renouvelerAccreditation("BUR-RES-2026-0001"))
                .thenReturn(unArrete("/x/y.pdf"));

        mockMvc.perform(post(BASE + "/BUR-RES-2026-0001/renouveler"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nouveauNumero").value("BUR-RES-2026-0001"))
                .andExpect(jsonPath("$.idDemande").value(1));
    }

    @Test
    void info_numeroInconnu_retourne404() throws Exception {
        when(arreteRepository.findByNumeroArrete("INCONNU")).thenReturn(Optional.empty());

        mockMvc.perform(get(BASE + "/INCONNU/info"))
                .andExpect(status().isNotFound());
    }

    @Test
    void info_numeroConnu_retourne200AvecEtablissementEtPromoteur() throws Exception {
        when(arreteRepository.findByNumeroArrete("BUR-RES-2026-0001"))
                .thenReturn(Optional.of(unArrete("/x/y.pdf")));

        mockMvc.perform(get(BASE + "/BUR-RES-2026-0001/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etablissement").value("ISIG"))
                .andExpect(jsonPath("$.promoteur").value("Ouedraogo Paul"))
                .andExpect(jsonPath("$.idDemande").value(1));
    }
}
