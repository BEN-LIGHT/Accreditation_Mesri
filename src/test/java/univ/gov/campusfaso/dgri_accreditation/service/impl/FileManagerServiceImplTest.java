package univ.gov.campusfaso.dgri_accreditation.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.config.FileStorageConfig;
import univ.gov.campusfaso.dgri_accreditation.config.FileStorageProperties;
import univ.gov.campusfaso.dgri_accreditation.dto.response.FileUploadResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.enums.FileStorageScope;
import univ.gov.campusfaso.dgri_accreditation.exceptions.BadRequestException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FileManagerServiceImplTest {

    @TempDir
    private Path tempDir;

    private FileStorageProperties properties;
    private FileStorageConfig config;
    private FileManagerServiceImpl service;

    @BeforeEach
    void setUp() {
        properties = new FileStorageProperties();
        properties.setBaseDir(tempDir.resolve("base").toString());
        properties.setCandidatureDir(tempDir.resolve("candidatures").toString());
        properties.setLegacyDir(tempDir.resolve("legacy").toString());
        properties.setPublicPathPrefix("/accreditations/uploads/");
        config = new FileStorageConfig(properties);
        service = new FileManagerServiceImpl(config, properties);
    }

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    private MultipartFile pdf(String filename, byte[] contenu) {
        return new MockMultipartFile("fichier", filename, "application/pdf", contenu);
    }

    // ------------------------------------------------------------------
    // assertUploadDirectoriesWritable (@PostConstruct)
    // ------------------------------------------------------------------

    @Test
    void assertUploadDirectoriesWritable_repertoiresAccessibles_neLanceRien() {
        service.assertUploadDirectoriesWritable();

        assertThat(Files.isDirectory(config.resolvedBaseDir())).isTrue();
        assertThat(Files.isDirectory(config.resolvedCandidatureDir())).isTrue();
        assertThat(Files.isDirectory(config.resolvedLegacyDir())).isTrue();
    }

    @Test
    void assertUploadDirectoriesWritable_cheminOccupeParUnFichier_lanceIllegalStateException() throws IOException {
        Files.write(tempDir.resolve("base"), "occupe".getBytes());

        assertThatThrownBy(() -> service.assertUploadDirectoriesWritable())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("n'est pas accessible en écriture");
    }

    // ------------------------------------------------------------------
    // store
    // ------------------------------------------------------------------

    @Test
    void store_fichierNull_lanceBadRequestException() {
        assertThatThrownBy(() -> service.store(null, FileStorageScope.DOCUMENTS, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("vide");
    }

    @Test
    void store_fichierVide_lanceBadRequestException() {
        MultipartFile vide = new MockMultipartFile("fichier", "a.pdf", "application/pdf", new byte[0]);

        assertThatThrownBy(() -> service.store(vide, FileStorageScope.DOCUMENTS, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("vide");
    }

    @Test
    void store_contentTypeNull_lanceBadRequestException() {
        MultipartFile file = new MockMultipartFile("fichier", "a.pdf", null, "x".getBytes());

        assertThatThrownBy(() -> service.store(file, FileStorageScope.DOCUMENTS, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("non autorisé");
    }

    @Test
    void store_contentTypeNonAutorise_lanceBadRequestException() {
        MultipartFile file = new MockMultipartFile("fichier", "a.exe", "application/x-msdownload", "x".getBytes());

        assertThatThrownBy(() -> service.store(file, FileStorageScope.DOCUMENTS, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("non autorisé");
    }

    @Test
    void store_tailleSuperieureAuMaximum_lanceBadRequestException() {
        properties.setMaxFileSizeBytes(3);
        MultipartFile file = pdf("a.pdf", "contenu-trop-long".getBytes());

        assertThatThrownBy(() -> service.store(file, FileStorageScope.DOCUMENTS, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("trop volumineux");
    }

    @Test
    void store_scopeCandidature_ecritDansLeRepertoireCandidature() {
        MultipartFile file = pdf("piece.pdf", "contenu".getBytes());

        FileUploadResponseDTO reponse = service.store(file, FileStorageScope.CANDIDATURE, "dossier-1");

        assertThat(reponse.getOriginalFilename()).isEqualTo("piece.pdf");
        assertThat(reponse.getContentType()).isEqualTo("application/pdf");
        assertThat(reponse.getStoredReference()).startsWith("/accreditations/uploads/candidatures/dossier-1/");
        assertThat(reponse.getStoredReference()).endsWith(".pdf");
    }

    @Test
    void store_sousRepertoireNullOuVide_utiliseGeneral() {
        MultipartFile file = pdf("piece.pdf", "contenu".getBytes());

        FileUploadResponseDTO reponse = service.store(file, FileStorageScope.DOCUMENTS, null);

        assertThat(reponse.getStoredReference()).contains("/documents/general/");
    }

    @Test
    void store_sousRepertoireAvecCaracteresSpeciaux_estAssaini() {
        MultipartFile file = pdf("piece.pdf", "contenu".getBytes());

        FileUploadResponseDTO reponse = service.store(file, FileStorageScope.PIECES, "  Dossier Spécial!! ");

        assertThat(reponse.getStoredReference()).contains("/pieces/dossier_sp_cial__/");
    }

    // ------------------------------------------------------------------
    // resolvePhysicalPath / loadAsResource / exists
    // ------------------------------------------------------------------

    @Test
    void resolvePhysicalPath_referenceNulle_lanceBadRequestException() {
        assertThatThrownBy(() -> service.resolvePhysicalPath(null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("vide");
    }

    @Test
    void resolvePhysicalPath_referenceVide_lanceBadRequestException() {
        assertThatThrownBy(() -> service.resolvePhysicalPath("   "))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("vide");
    }

    @Test
    void resolvePhysicalPath_referenceAvecTraversee_lanceBadRequestException() {
        assertThatThrownBy(() -> service.resolvePhysicalPath("documents/../../etc/passwd"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("invalide");
    }

    @Test
    void resolvePhysicalPath_fichierExistant_retourneLeChemin() throws IOException {
        FileUploadResponseDTO reponse = service.store(pdf("piece.pdf", "contenu".getBytes()), FileStorageScope.DOCUMENTS, "d1");

        Path chemin = service.resolvePhysicalPath(reponse.getStoredReference());

        assertThat(Files.exists(chemin)).isTrue();
    }

    @Test
    void resolvePhysicalPath_absentMaisPresentDansLegacy_retourneLeCheminLegacy() throws IOException {
        Files.createDirectories(config.resolvedLegacyDir());
        Files.write(config.resolvedLegacyDir().resolve("ancien.pdf"), "x".getBytes());

        Path chemin = service.resolvePhysicalPath("documents/ancien.pdf");

        assertThat(chemin).isEqualTo(config.resolvedLegacyDir().resolve("ancien.pdf"));
    }

    @Test
    void resolvePhysicalPath_absentEtAbsentDuLegacy_retourneLeCheminCandidatMemeInexistant() {
        Path chemin = service.resolvePhysicalPath("documents/inconnu.pdf");

        assertThat(Files.exists(chemin)).isFalse();
    }

    @Test
    void loadAsResource_fichierExistant_retourneUneRessourceLisible() throws IOException {
        FileUploadResponseDTO reponse = service.store(pdf("piece.pdf", "contenu".getBytes()), FileStorageScope.DOCUMENTS, "d1");

        Resource resource = service.loadAsResource(reponse.getStoredReference());

        assertThat(resource.exists()).isTrue();
        assertThat(resource.isReadable()).isTrue();
    }

    @Test
    void loadAsResource_fichierIntrouvable_lanceResourceNotFoundException() {
        assertThatThrownBy(() -> service.loadAsResource("documents/inconnu.pdf"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void exists_referenceNulle_retourneFaux() {
        assertThat(service.exists(null)).isFalse();
    }

    @Test
    void exists_referenceVide_retourneFaux() {
        assertThat(service.exists("  ")).isFalse();
    }

    @Test
    void exists_referenceInvalide_retourneFauxSansPropagerException() {
        assertThat(service.exists("documents/../../etc/passwd")).isFalse();
    }

    @Test
    void exists_fichierExistant_retourneVrai() throws IOException {
        FileUploadResponseDTO reponse = service.store(pdf("piece.pdf", "contenu".getBytes()), FileStorageScope.DOCUMENTS, "d1");

        assertThat(service.exists(reponse.getStoredReference())).isTrue();
    }

    @Test
    void exists_fichierAbsent_retourneFaux() {
        assertThat(service.exists("documents/inconnu.pdf")).isFalse();
    }

    // ------------------------------------------------------------------
    // delete
    // ------------------------------------------------------------------

    @Test
    void delete_referenceNulle_neFaitRien() {
        assertThatCode(() -> service.delete(null)).doesNotThrowAnyException();
        assertThatCode(() -> service.delete("  ")).doesNotThrowAnyException();
    }

    @Test
    void delete_fichierExistant_leSupprime() throws IOException {
        FileUploadResponseDTO reponse = service.store(pdf("piece.pdf", "contenu".getBytes()), FileStorageScope.DOCUMENTS, "d1");
        Path chemin = service.resolvePhysicalPath(reponse.getStoredReference());
        assertThat(Files.exists(chemin)).isTrue();

        service.delete(reponse.getStoredReference());

        assertThat(Files.exists(chemin)).isFalse();
    }

    @Test
    void delete_fichierAbsent_neLanceRien() {
        assertThatCode(() -> service.delete("documents/inconnu.pdf")).doesNotThrowAnyException();
    }

    @Test
    void delete_dossierNonVide_lanceBadRequestException() throws IOException {
        Path dossier = config.resolvedBaseDir().resolve("documents/general");
        Files.createDirectories(dossier);
        Files.write(dossier.resolve("fichier.txt"), "x".getBytes());

        assertThatThrownBy(() -> service.delete("documents/general"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("suppression");
    }

    // ------------------------------------------------------------------
    // toPublicUrl
    // ------------------------------------------------------------------

    @Test
    void toPublicUrl_referenceNulle_retourneNull() {
        assertThat(service.toPublicUrl(null)).isNull();
    }

    @Test
    void toPublicUrl_referenceVide_retourneVide() {
        assertThat(service.toPublicUrl("")).isEmpty();
    }

    @Test
    void toPublicUrl_dejaUneUrlAbsolue_estRetourneeTelleQuelle() {
        assertThat(service.toPublicUrl("https://cdn.bf/x.pdf")).isEqualTo("https://cdn.bf/x.pdf");
    }

    @Test
    void toPublicUrl_avecPublicBaseUrl_prefixeAvecCetteBase() {
        properties.setPublicBaseUrl("https://cdn.campusfaso.bf/");

        String url = service.toPublicUrl("/accreditations/uploads/documents/general/x.pdf");

        assertThat(url).isEqualTo("https://cdn.campusfaso.bf/accreditations/uploads/documents/general/x.pdf");
    }

    @Test
    void toPublicUrl_sansPublicBaseUrlNiContexteServlet_retourneLeCheminRelatif() {
        properties.setPublicBaseUrl("");
        RequestContextHolder.resetRequestAttributes();

        String url = service.toPublicUrl("documents/general/x.pdf");

        assertThat(url).isEqualTo("/accreditations/uploads/documents/general/x.pdf");
    }

    @Test
    void toPublicUrl_sansPublicBaseUrlAvecContexteServlet_construitUneUrlAbsolue() {
        properties.setPublicBaseUrl("");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setScheme("https");
        request.setServerName("dgri.campusfaso.bf");
        request.setServerPort(443);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        String url = service.toPublicUrl("documents/general/x.pdf");

        assertThat(url).contains("/accreditations/uploads/documents/general/x.pdf");
    }

    // ------------------------------------------------------------------
    // Helpers prives — precision par reflexion
    // ------------------------------------------------------------------

    private Object invoke(String methodName, Class<?>[] types, Object... args) throws Exception {
        Method m = FileManagerServiceImpl.class.getDeclaredMethod(methodName, types);
        m.setAccessible(true);
        return m.invoke(service, args);
    }

    @Test
    void extractExtension_nomAvecPoint_retourneExtensionAvecLePoint() throws Exception {
        assertThat(invoke("extractExtension", new Class[]{String.class}, "rapport.final.pdf")).isEqualTo(".pdf");
    }

    @Test
    void extractExtension_nomSansPoint_retourneChaineVide() throws Exception {
        assertThat(invoke("extractExtension", new Class[]{String.class}, "rapport")).isEqualTo("");
    }

    @Test
    void extractExtension_nomNull_retourneChaineVide() throws Exception {
        assertThat(invoke("extractExtension", new Class[]{String.class}, (Object) null)).isEqualTo("");
    }

    @Test
    void resolveScope_segmentReconnu_retourneLeScopeCorrespondant() throws Exception {
        assertThat(invoke("resolveScope", new Class[]{String.class}, "candidatures/x.pdf"))
                .isEqualTo(FileStorageScope.CANDIDATURE);
    }

    @Test
    void resolveScope_segmentInconnu_retombeSurDocuments() throws Exception {
        assertThat(invoke("resolveScope", new Class[]{String.class}, "autre/x.pdf"))
                .isEqualTo(FileStorageScope.DOCUMENTS);
    }

    @Test
    void stripScopePrefix_relativeKeyEgalAuSegment_retourneChaineVide() throws Exception {
        assertThat(invoke("stripScopePrefix", new Class[]{String.class, FileStorageScope.class},
                "documents", FileStorageScope.DOCUMENTS)).isEqualTo("");
    }

    @Test
    void stripScopePrefix_relativeKeySansLePrefixe_estInchange() throws Exception {
        assertThat(invoke("stripScopePrefix", new Class[]{String.class, FileStorageScope.class},
                "autrechose/x.pdf", FileStorageScope.DOCUMENTS)).isEqualTo("autrechose/x.pdf");
    }

    @Test
    void sanitizeSubdirectory_null_retourneGeneral() throws Exception {
        assertThat(invoke("sanitizeSubdirectory", new Class[]{String.class}, (Object) null)).isEqualTo("general");
    }

    @Test
    void sanitizeSubdirectory_avecAntiSlashsEtSlashsDeTeteEtDeFin_lesRetire() throws Exception {
        // Seuls les "/" en tete/fin sont retires ; les doublons internes ("//") sont conserves tels quels.
        assertThat(invoke("sanitizeSubdirectory", new Class[]{String.class}, "\\dossier\\sous//dossier/"))
                .isEqualTo("dossier/sous//dossier");
    }
}
