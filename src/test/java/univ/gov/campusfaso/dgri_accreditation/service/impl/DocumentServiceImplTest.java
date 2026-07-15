package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import com.github.dozermapper.core.MappingException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DossierSuiviDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.NotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Document;
import univ.gov.campusfaso.dgri_accreditation.entities.DossierSuivi;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDocument;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutValidationDocument;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DocumentRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DossierSuiviRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDocumentRepository;
import univ.gov.campusfaso.dgri_accreditation.service.AuditService;
import univ.gov.campusfaso.dgri_accreditation.service.DocumentService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;
import univ.gov.campusfaso.dgri_accreditation.utils.FileExtension;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentServiceImplTest {

    @Mock
    private DocumentRepository documentRepository;
    @Mock
    private DossierSuiviRepository dossierSuiviRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private DemandeAccreditationRepository demandeAccreditationRepository;
    @Mock
    private TypeDocumentRepository typeDocumentRepository;
    @Mock
    private DateFormatter dateFormatter;
    @Mock
    private FileExtension fileExtension;
    @Mock
    private Mapper mapper;
    @Mock
    private AuditService auditService;
    @Mock
    private DocumentService self;

    private DocumentServiceImpl documentService;

    @BeforeEach
    void setUp() {
        documentService = new DocumentServiceImpl(documentRepository, dossierSuiviRepository, notificationRepository,
                demandeAccreditationRepository, typeDocumentRepository, dateFormatter, fileExtension, mapper,
                auditService, self);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private Document unDocument(Long id) {
        Document d = new Document();
        d.setIdDocument(id);
        d.setNomDocument("piece.pdf");
        return d;
    }

    private DocumentDTO dtoAvecType(Long idType) {
        DocumentDTO dto = new DocumentDTO();
        TypeDocumentDTO type = new TypeDocumentDTO();
        type.setIdTypeDocument(idType);
        dto.setTypeDocument(type);
        return dto;
    }

    // ------------------------------------------------------------------
    // findAll / findByDemande / findById
    // ------------------------------------------------------------------

    @Test
    void findAll_mappeChaqueDocument() {
        when(documentRepository.findAll()).thenReturn(List.of(unDocument(1L), unDocument(2L)));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        List<DocumentDTO> resultat = documentService.findAll();

        assertThat(resultat).hasSize(2);
    }

    @Test
    void findByDemande_delegueAuRepository() {
        when(documentRepository.findByDemandeAccreditationIdDemandeAccreditation(1L))
                .thenReturn(List.of(unDocument(1L)));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        assertThat(documentService.findByDemande(1L)).hasSize(1);
    }

    @Test
    void findById_documentTrouve_retourneDto() {
        when(documentRepository.findById(1L)).thenReturn(Optional.of(unDocument(1L)));
        DocumentDTO dto = new DocumentDTO();
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(dto);
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        DocumentDTO resultat = documentService.findById(1L);

        assertThat(resultat.getDateDepotString()).isEqualTo("14/07/2026");
    }

    @Test
    void findById_documentInconnu_lanceResourceNotFoundException() {
        when(documentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ------------------------------------------------------------------
    // create
    // ------------------------------------------------------------------

    @Test
    void create_dtoNull_lanceDtoNullException() {
        assertThatThrownBy(() -> documentService.create(null))
                .isInstanceOf(DtoNullException.class);
    }

    @Test
    void create_typeDocumentInconnu_lanceResourceNotFoundException() {
        DocumentDTO dto = dtoAvecType(5L);
        when(typeDocumentRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_brancheDossierSuivi_absent_lanceNoSuchElementException() {
        DocumentDTO dto = dtoAvecType(5L);
        when(typeDocumentRepository.findById(5L)).thenReturn(Optional.of(new TypeDocument()));

        assertThatThrownBy(() -> documentService.create(dto))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void create_brancheDossierSuivi_inconnu_lanceResourceNotFoundException() {
        DocumentDTO dto = dtoAvecType(5L);
        DossierSuiviDTO dossierSuiviDTO = new DossierSuiviDTO();
        dossierSuiviDTO.setIdDossierSuivi(7L);
        dto.setDossierSuivi(dossierSuiviDTO);
        when(typeDocumentRepository.findById(5L)).thenReturn(Optional.of(new TypeDocument()));
        when(dossierSuiviRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_brancheDossierSuivi_trouve_creeLeDocument() {
        DocumentDTO dto = dtoAvecType(5L);
        DossierSuiviDTO dossierSuiviDTO = new DossierSuiviDTO();
        dossierSuiviDTO.setIdDossierSuivi(7L);
        dto.setDossierSuivi(dossierSuiviDTO);
        when(typeDocumentRepository.findById(5L)).thenReturn(Optional.of(new TypeDocument()));
        when(dossierSuiviRepository.findById(7L)).thenReturn(Optional.of(new DossierSuivi()));
        Document mappe = new Document();
        mappe.setStatutValidation(null);
        when(mapper.map(dto, Document.class)).thenReturn(mappe);
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());

        documentService.create(dto);

        ArgumentCaptor<Document> captor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(captor.capture());
        assertThat(captor.getValue().getStatutValidation()).isEqualTo(EStatutValidationDocument.EN_ATTENTE);
    }

    @Test
    void create_brancheNotification_inconnue_lanceResourceNotFoundException() {
        DocumentDTO dto = dtoAvecType(5L);
        NotificationDTO notificationDTO = new NotificationDTO();
        notificationDTO.setIdNotification(3L);
        dto.setNotification(notificationDTO);
        when(typeDocumentRepository.findById(5L)).thenReturn(Optional.of(new TypeDocument()));
        when(notificationRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_brancheDemande_trouvee_neReecrasePasStatutValidationDejaMappe() {
        DocumentDTO dto = dtoAvecType(5L);
        DemandeAccreditationDTO demandeDTO = new DemandeAccreditationDTO();
        demandeDTO.setIdDemandeAccreditation(9L);
        dto.setDemandeAccreditation(demandeDTO);
        when(typeDocumentRepository.findById(5L)).thenReturn(Optional.of(new TypeDocument()));
        when(demandeAccreditationRepository.findById(9L)).thenReturn(Optional.of(new DemandeAccreditation()));
        Document mappe = new Document();
        mappe.setStatutValidation(EStatutValidationDocument.VALIDEE);
        when(mapper.map(dto, Document.class)).thenReturn(mappe);
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());

        documentService.create(dto);

        ArgumentCaptor<Document> captor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(captor.capture());
        assertThat(captor.getValue().getStatutValidation()).isEqualTo(EStatutValidationDocument.VALIDEE);
    }

    @Test
    void create_brancheDemande_inconnue_lanceResourceNotFoundException() {
        DocumentDTO dto = dtoAvecType(5L);
        DemandeAccreditationDTO demandeDTO = new DemandeAccreditationDTO();
        demandeDTO.setIdDemandeAccreditation(9L);
        dto.setDemandeAccreditation(demandeDTO);
        when(typeDocumentRepository.findById(5L)).thenReturn(Optional.of(new TypeDocument()));
        when(demandeAccreditationRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ------------------------------------------------------------------
    // update
    // ------------------------------------------------------------------

    @Test
    void update_documentInconnu_lanceResourceNotFoundException() {
        when(documentRepository.findById(1L)).thenReturn(Optional.empty());
        DocumentDTO dto = new DocumentDTO();

        assertThatThrownBy(() -> documentService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idDocumentNull_lanceNullPointerException() {
        when(documentRepository.findById(1L)).thenReturn(Optional.of(unDocument(1L)));
        DocumentDTO dto = new DocumentDTO();

        assertThatThrownBy(() -> documentService.update(1L, dto))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void update_idDocumentDifferent_lanceResourceNotFoundException() {
        when(documentRepository.findById(1L)).thenReturn(Optional.of(unDocument(1L)));
        DocumentDTO dto = new DocumentDTO();
        dto.setIdDocument(2L);

        assertThatThrownBy(() -> documentService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_statutValidationNonMappe_reprendCeluiDeLExistant() {
        Document existant = unDocument(1L);
        existant.setStatutValidation(EStatutValidationDocument.REJETEE);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(existant));
        DocumentDTO dto = new DocumentDTO();
        dto.setIdDocument(1L);
        Document mappe = new Document();
        mappe.setStatutValidation(null);
        when(mapper.map(dto, Document.class)).thenReturn(mappe);
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        documentService.update(1L, dto);

        ArgumentCaptor<Document> captor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(captor.capture());
        assertThat(captor.getValue().getStatutValidation()).isEqualTo(EStatutValidationDocument.REJETEE);
    }

    @Test
    void update_statutValidationMappe_estConserve() {
        Document existant = unDocument(1L);
        existant.setStatutValidation(EStatutValidationDocument.REJETEE);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(existant));
        DocumentDTO dto = new DocumentDTO();
        dto.setIdDocument(1L);
        Document mappe = new Document();
        mappe.setStatutValidation(EStatutValidationDocument.VALIDEE);
        when(mapper.map(dto, Document.class)).thenReturn(mappe);
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");

        documentService.update(1L, dto);

        ArgumentCaptor<Document> captor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(captor.capture());
        assertThat(captor.getValue().getStatutValidation()).isEqualTo(EStatutValidationDocument.VALIDEE);
    }

    // ------------------------------------------------------------------
    // delete
    // ------------------------------------------------------------------

    @Test
    void delete_documentInconnu_lanceResourceNotFoundException() {
        when(documentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_documentTrouve_desactive() {
        Document doc = unDocument(1L);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));

        documentService.delete(1L);

        assertThat(doc.getStatut().getIdStatut()).isEqualTo(univ.gov.campusfaso.dgri_accreditation.enums.EStatut.INACTIF);
        assertThat(doc.getLastModifiedDate()).isNotNull();
        verify(documentRepository).save(doc);
    }

    // ------------------------------------------------------------------
    // valider / rejeter (+ acteurCourant)
    // ------------------------------------------------------------------

    @Test
    void valider_documentInconnu_lanceResourceNotFoundException() {
        when(documentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.valider(1L, "OK"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void valider_documentTrouveAvecUtilisateurAuthentifie_valideEtTraceAudit() {
        Document doc = unDocument(1L);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("agent1", null));

        documentService.valider(1L, "Conforme");

        assertThat(doc.getStatutValidation()).isEqualTo(EStatutValidationDocument.VALIDEE);
        assertThat(doc.getCommentaireValidation()).isEqualTo("Conforme");
        assertThat(doc.getValidePar()).isEqualTo("agent1");
        assertThat(doc.getDateValidation()).isNotNull();
        verify(auditService).tracer("PIECE_VALIDEE", "Document", 1L, "Conforme");
    }

    @Test
    void valider_sansAuthentification_utiliseSystemCommeValidateur() {
        Document doc = unDocument(1L);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");
        SecurityContextHolder.clearContext();

        documentService.valider(1L, "Conforme");

        assertThat(doc.getValidePar()).isEqualTo("system");
    }

    @Test
    void valider_authentificationAvecNomVide_utiliseSystemCommeValidateur() {
        Document doc = unDocument(1L);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("", null));

        documentService.valider(1L, "Conforme");

        assertThat(doc.getValidePar()).isEqualTo("system");
    }

    @Test
    void rejeter_documentInconnu_lanceResourceNotFoundException() {
        when(documentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentService.rejeter(1L, "Incomplet"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void rejeter_documentTrouve_rejetteEtTraceAudit() {
        Document doc = unDocument(1L);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(any(Document.class), eq(DocumentDTO.class))).thenReturn(new DocumentDTO());
        when(dateFormatter.getInstantDateString(any())).thenReturn("14/07/2026");
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("agent2", null));

        documentService.rejeter(1L, "Piece illisible");

        assertThat(doc.getStatutValidation()).isEqualTo(EStatutValidationDocument.REJETEE);
        assertThat(doc.getCommentaireValidation()).isEqualTo("Piece illisible");
        assertThat(doc.getValidePar()).isEqualTo("agent2");
        verify(auditService).tracer("PIECE_REJETEE", "Document", 1L, "Piece illisible");
    }

    // ------------------------------------------------------------------
    // mapToDTO(null) — branche inaccessible via l'API publique, testee par reflexion
    // ------------------------------------------------------------------

    @Test
    void mapToDTO_documentNull_retourneDtoVideSansAppelerLeMapper() throws Exception {
        Method mapToDTO = DocumentServiceImpl.class.getDeclaredMethod("mapToDTO", Document.class);
        mapToDTO.setAccessible(true);

        DocumentDTO resultat = (DocumentDTO) mapToDTO.invoke(documentService, (Document) null);

        assertThat(resultat).isEqualTo(new DocumentDTO());
        verify(mapper, never()).map(any(), eq(DocumentDTO.class));
    }

    // ------------------------------------------------------------------
    // saveDocument
    // ------------------------------------------------------------------

    @Test
    void saveDocument_extensionNonAutorisee_lanceFileNotSupportedException(@TempDir Path tempDir) {
        MultipartFile file = new MockMultipartFile("file", "rapport.pdf", "application/pdf", "contenu".getBytes());
        when(fileExtension.getFileExtension("rapport.pdf")).thenReturn("pdf");
        DemandeAccreditationDTO objet = new DemandeAccreditationDTO();
        MultipartFile[] fichiers = {file};
        Map<String, String> metadata = new HashMap<>();
        String dossier = tempDir.toString();

        assertThatThrownBy(() -> documentService.saveDocument(objet, fichiers, metadata, dossier))
                .isInstanceOf(FileNotSupportedException.class);
    }

    @Test
    void saveDocument_metadataManquante_lanceIOException(@TempDir Path tempDir) {
        MultipartFile file = new MockMultipartFile("file", "archive.zip", "application/zip", "contenu".getBytes());
        when(fileExtension.getFileExtension("archive.zip")).thenReturn("zip");

        assertThatThrownBy(() -> documentService.saveDocument(
                new DemandeAccreditationDTO(), new MultipartFile[]{file}, new HashMap<>(), tempDir.toString()))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Missing metadata");
    }

    @Test
    void saveDocument_typeDocumentIntrouvable_lanceMappingException(@TempDir Path tempDir) {
        MultipartFile file = new MockMultipartFile("file", "archive.zip", "application/zip", "contenu".getBytes());
        when(fileExtension.getFileExtension("archive.zip")).thenReturn("zip");
        Map<String, String> metadata = new HashMap<>();
        metadata.put("archive.zip", "Statuts");
        DemandeAccreditationDTO objet = new DemandeAccreditationDTO();
        when(mapper.map(objet, DemandeAccreditationDTO.class)).thenReturn(objet);
        when(typeDocumentRepository.findTypeDocumentByLibelleTypeDocument("Statuts"))
                .thenThrow(new MappingException("boom"));
        MultipartFile[] fichiers = {file};
        String dossier = tempDir.toString();

        assertThatThrownBy(() -> documentService.saveDocument(objet, fichiers, metadata, dossier))
                .isInstanceOf(MappingException.class)
                .hasMessageContaining("archive.zip");
    }

    @Test
    void saveDocument_objetDemandeAccreditation_creeEtEcritLeFichier(@TempDir Path tempDir) throws Exception {
        byte[] contenu = "contenu-zip".getBytes();
        MultipartFile file = new MockMultipartFile("file", "archive.zip", "application/zip", contenu);
        when(fileExtension.getFileExtension("archive.zip")).thenReturn("zip");
        Map<String, String> metadata = new HashMap<>();
        metadata.put("archive.zip", "Statuts");
        DemandeAccreditationDTO objet = new DemandeAccreditationDTO();
        when(mapper.map(objet, DemandeAccreditationDTO.class)).thenReturn(objet);
        TypeDocument typeDocument = new TypeDocument();
        when(typeDocumentRepository.findTypeDocumentByLibelleTypeDocument("Statuts")).thenReturn(typeDocument);
        when(mapper.map(typeDocument, TypeDocumentDTO.class)).thenReturn(new TypeDocumentDTO());
        DocumentDTO cree = new DocumentDTO();
        cree.setNomDocument("archive.zip");
        when(self.create(any(DocumentDTO.class))).thenReturn(cree);

        List<DocumentDTO> resultat = documentService.saveDocument(
                objet, new MultipartFile[]{file}, metadata, tempDir.toString());

        assertThat(resultat).hasSize(1);
        verify(self).create(any(DocumentDTO.class));
        Path fichierEcrit = tempDir.resolve("archive.zip");
        assertThat(Files.exists(fichierEcrit)).isTrue();
        assertThat(Files.readAllBytes(fichierEcrit)).isEqualTo(contenu);
    }

    @Test
    void saveDocument_objetDossierSuivi_construitLeDtoDossierSuivi(@TempDir Path tempDir) throws Exception {
        MultipartFile file = new MockMultipartFile("file", "releve.tar", "application/x-tar", "x".getBytes());
        when(fileExtension.getFileExtension("releve.tar")).thenReturn("tar");
        Map<String, String> metadata = new HashMap<>();
        metadata.put("releve.tar", "Releve");
        DossierSuiviDTO objet = new DossierSuiviDTO();
        when(mapper.map(objet, DossierSuiviDTO.class)).thenReturn(objet);
        TypeDocument typeDocument = new TypeDocument();
        when(typeDocumentRepository.findTypeDocumentByLibelleTypeDocument("Releve")).thenReturn(typeDocument);
        when(mapper.map(typeDocument, TypeDocumentDTO.class)).thenReturn(new TypeDocumentDTO());
        DocumentDTO cree = new DocumentDTO();
        cree.setNomDocument("releve.tar");
        when(self.create(any(DocumentDTO.class))).thenReturn(cree);

        documentService.saveDocument(objet, new MultipartFile[]{file}, metadata, tempDir.toString());

        ArgumentCaptor<DocumentDTO> captor = ArgumentCaptor.forClass(DocumentDTO.class);
        verify(self).create(captor.capture());
        assertThat(captor.getValue().getDossierSuivi()).isSameAs(objet);
    }

    @Test
    void saveDocument_objetAutre_construitLeDtoNotification(@TempDir Path tempDir) throws Exception {
        MultipartFile file = new MockMultipartFile("file", "avis.gz", "application/gzip", "x".getBytes());
        when(fileExtension.getFileExtension("avis.gz")).thenReturn("gz");
        Map<String, String> metadata = new HashMap<>();
        metadata.put("avis.gz", "Avis");
        Notification objet = new Notification();
        NotificationDTO notificationDTO = new NotificationDTO();
        when(mapper.map(objet, NotificationDTO.class)).thenReturn(notificationDTO);
        TypeDocument typeDocument = new TypeDocument();
        when(typeDocumentRepository.findTypeDocumentByLibelleTypeDocument("Avis")).thenReturn(typeDocument);
        when(mapper.map(typeDocument, TypeDocumentDTO.class)).thenReturn(new TypeDocumentDTO());
        DocumentDTO cree = new DocumentDTO();
        cree.setNomDocument("avis.gz");
        when(self.create(any(DocumentDTO.class))).thenReturn(cree);

        documentService.saveDocument(objet, new MultipartFile[]{file}, metadata, tempDir.toString());

        ArgumentCaptor<DocumentDTO> captor = ArgumentCaptor.forClass(DocumentDTO.class);
        verify(self).create(captor.capture());
        assertThat(captor.getValue().getNotification()).isSameAs(notificationDTO);
    }

    @Test
    void saveDocument_echecEcritureFichier_lanceIOExceptionEnveloppee(@TempDir Path tempDir) throws Exception {
        // Le "dossier" cible est en realite un fichier existant : Files.createDirectories
        // echoue avec FileAlreadyExistsException (sous-classe d'IOException).
        Path fauxDossier = tempDir.resolve("cible");
        Files.write(fauxDossier, "occupe".getBytes());
        String uploadDirname = fauxDossier.toString();

        MultipartFile file = new MockMultipartFile("file", "archive.zip", "application/zip", "x".getBytes());
        when(fileExtension.getFileExtension("archive.zip")).thenReturn("zip");
        Map<String, String> metadata = new HashMap<>();
        metadata.put("archive.zip", "Statuts");
        DemandeAccreditationDTO objet = new DemandeAccreditationDTO();
        when(mapper.map(objet, DemandeAccreditationDTO.class)).thenReturn(objet);
        TypeDocument typeDocument = new TypeDocument();
        when(typeDocumentRepository.findTypeDocumentByLibelleTypeDocument("Statuts")).thenReturn(typeDocument);
        when(mapper.map(typeDocument, TypeDocumentDTO.class)).thenReturn(new TypeDocumentDTO());
        DocumentDTO cree = new DocumentDTO();
        cree.setNomDocument("archive.zip");
        when(self.create(any(DocumentDTO.class))).thenReturn(cree);

        assertThatThrownBy(() -> documentService.saveDocument(
                objet, new MultipartFile[]{file}, metadata, uploadDirname))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Error saving file");
    }
}
