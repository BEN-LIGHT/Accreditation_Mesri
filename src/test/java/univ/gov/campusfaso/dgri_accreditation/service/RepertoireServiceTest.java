package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutEtablissement;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepertoireServiceTest {

    @Mock
    private EtablissementRepository etablissementRepository;

    private RepertoireService repertoireService;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        repertoireService = new RepertoireService(etablissementRepository);
    }

    private Etablissement etablissement(String nom, String sigle, String region, String siteWeb) {
        Etablissement e = new Etablissement();
        e.setNomEtablissement(nom);
        e.setSigle(sigle);
        e.setRegion(region);
        e.setProvince("Kadiogo");
        e.setCommune("Ouagadougou");
        e.setEmailEtablissement("contact@" + nom.toLowerCase() + ".bf");
        e.setSiteWeb(siteWeb);
        return e;
    }

    @Test
    void listerAccredites_delegueAuRepositoryAvecStatutOuvert() {
        when(etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT))
                .thenReturn(List.of(etablissement("ISIG", "ISIG", "Centre", "isig.bf")));

        assertThat(repertoireService.listerAccredites()).hasSize(1);
    }

    @Test
    void listerAccreditesParRegion_delegueAuRepositoryAvecRegion() {
        when(etablissementRepository.findByStatutEtablissementAndRegion(EStatutEtablissement.OUVERT, "Centre"))
                .thenReturn(List.of(etablissement("ISIG", "ISIG", "Centre", "isig.bf")));

        assertThat(repertoireService.listerAccreditesParRegion("Centre")).hasSize(1);
    }

    @Test
    void exporterCsv_listeVide_retourneUniquementEntete() {
        when(etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT)).thenReturn(List.of());

        String csv = repertoireService.exporterCsv();

        assertThat(csv).isEqualTo("nom;sigle;region;province;commune;email;site_web\n");
    }

    @Test
    void exporterCsv_champsAvecPointVirguleEtRetourLigne_estEchappe() {
        Etablissement e = etablissement("ISIG", "ISIG;X", "Centre\nSud", "isig.bf");
        when(etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT))
                .thenReturn(List.of(e));

        String csv = repertoireService.exporterCsv();

        assertThat(csv).contains("ISIG,X").contains("Centre Sud").doesNotContain("ISIG;X");
    }

    @Test
    void exporterCsv_champsNuls_neLancePasExceptionEtProduitChainesVides() {
        Etablissement e = new Etablissement();
        e.setNomEtablissement(null);
        e.setSigle(null);
        e.setRegion(null);
        e.setProvince(null);
        e.setCommune(null);
        e.setEmailEtablissement(null);
        e.setSiteWeb(null);
        when(etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT))
                .thenReturn(List.of(e));

        String csv = repertoireService.exporterCsv();

        assertThat(csv).isEqualTo("nom;sigle;region;province;commune;email;site_web\n;;;;;;\n");
    }

    @Test
    void exporterExcel_retourneOctetsXlsxValides() throws Exception {
        when(etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT))
                .thenReturn(List.of(etablissement("ISIG", "ISIG", "Centre", "isig.bf")));

        byte[] xlsx = repertoireService.exporterExcel();

        assertThat(xlsx).isNotEmpty();
        // Un fichier .xlsx est une archive ZIP : signature "PK".
        assertThat(xlsx[0]).isEqualTo((byte) 'P');
        assertThat(xlsx[1]).isEqualTo((byte) 'K');
    }

    @Test
    void exporterExcel_champsNuls_neLancePasException() throws Exception {
        Etablissement e = new Etablissement();
        when(etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT))
                .thenReturn(List.of(e));

        byte[] xlsx = repertoireService.exporterExcel();

        assertThat(xlsx).isNotEmpty();
    }

    @Test
    void exporterExcel_listeVide_retourneClasseurAvecEnteteSeulement() throws Exception {
        when(etablissementRepository.findByStatutEtablissement(EStatutEtablissement.OUVERT)).thenReturn(List.of());

        byte[] xlsx = repertoireService.exporterExcel();

        assertThat(xlsx).isNotEmpty();
    }
}
