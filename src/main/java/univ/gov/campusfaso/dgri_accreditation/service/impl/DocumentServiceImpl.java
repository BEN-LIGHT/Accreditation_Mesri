package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import com.github.dozermapper.core.MappingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.entities.*;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutValidationDocument;
import univ.gov.campusfaso.dgri_accreditation.repositories.*;
import univ.gov.campusfaso.dgri_accreditation.dto.*;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.AuditService;
import univ.gov.campusfaso.dgri_accreditation.service.DocumentService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;
import univ.gov.campusfaso.dgri_accreditation.utils.FileExtension;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

@Service
@Slf4j
public class DocumentServiceImpl implements DocumentService {

	private static final String ENTITE_DOCUMENT = "Document ";

	private final DocumentRepository documentRepository;
	private final DossierSuiviRepository dossierSuiviRepository;
	private final NotificationRepository notificationRepository;
	private final DemandeAccreditationRepository demandeAccreditationRepository;
	private final TypeDocumentRepository typeDocumentRepository;
	private final DateFormatter dateFormatter;
	private final FileExtension fileExtension;
	private final Mapper mapper;
	private final AuditService auditService;

	// Auto-injection paresseuse : permet d'appeler create() via le proxy Spring
	// (self.create(...)) plutôt que par auto-invocation directe (this.create(...)),
	// qui contournerait le proxy AOP et rendrait son @Transactional inopérant.
	// @Lazy sur le paramètre casse le cycle de création du bean (le proxy n'existe
	// pas encore au moment de la construction de l'instance qu'il proxifie) tout en
	// passant par le constructeur plutôt que par field injection.
	private final DocumentService self;

	@Autowired
	public DocumentServiceImpl(DocumentRepository documentRepository,
								DossierSuiviRepository dossierSuiviRepository,
								NotificationRepository notificationRepository,
								DemandeAccreditationRepository demandeAccreditationRepository,
								TypeDocumentRepository typeDocumentRepository,
								DateFormatter dateFormatter,
								FileExtension fileExtension,
								Mapper mapper,
								AuditService auditService,
								@Lazy DocumentService self) {
		this.documentRepository = documentRepository;
		this.dossierSuiviRepository = dossierSuiviRepository;
		this.notificationRepository = notificationRepository;
		this.demandeAccreditationRepository = demandeAccreditationRepository;
		this.typeDocumentRepository = typeDocumentRepository;
		this.dateFormatter = dateFormatter;
		this.fileExtension = fileExtension;
		this.mapper = mapper;
		this.auditService = auditService;
		this.self = self;
	}

	@Override
	public List<DocumentDTO> findAll() {
		return documentRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<DocumentDTO> findByDemande(Long idDemande) {
		return documentRepository.findByDemandeAccreditationIdDemandeAccreditation(idDemande)
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}

	@Override
	public DocumentDTO findById(Long id) {
		Document document = documentRepository.findById(id)
									.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOCUMENT, id)));
		return mapToDTO(document);
	}
	
	@Override
	@Transactional
	public DocumentDTO create(DocumentDTO createDocumentDTO) {
		if (createDocumentDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		
		Optional<Long> idDemande = Optional.ofNullable(createDocumentDTO.getDemandeAccreditation())
										   .map(DemandeAccreditationDTO::getIdDemandeAccreditation);
		log.debug("Création document — idDemande={}", idDemande.orElse(null));

		Optional<Long> idNotification = Optional.ofNullable(createDocumentDTO.getNotification())
												.map(NotificationDTO::getIdNotification);
		
		Optional<Long> idDossierSuivi = Optional.ofNullable(createDocumentDTO.getDossierSuivi())
												.map(DossierSuiviDTO::getIdDossierSuivi);
		
		Long idTypeDocument = createDocumentDTO.getTypeDocument().getIdTypeDocument();
		typeDocumentRepository.findById(idTypeDocument)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type document ", idTypeDocument)));
		
		if (!idDemande.isPresent() && !idNotification.isPresent()) {
			dossierSuiviRepository.findById(idDossierSuivi.get())
					.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Dossier suivi ", idDossierSuivi.get())));

		} else if (!idDemande.isPresent() && !idDossierSuivi.isPresent()) {
			notificationRepository.findById(idNotification.get())
					.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Notification ", idNotification.get())));
			
		} else {
			demandeAccreditationRepository.findById(idDemande.get())
					.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Demande ", idDemande.get())));
		}
		
		Document document = mapper.map(createDocumentDTO, Document.class);
		// Dozer écrase le champ avec le null du DTO source (qui ne connaît pas
		// encore l'état de validation à la création) : sans ce filet, l'INSERT
		// viole la contrainte NOT NULL de la colonne statut_validation.
		if (document.getStatutValidation() == null) {
			document.setStatutValidation(EStatutValidationDocument.EN_ATTENTE);
		}
		document = documentRepository.save(document);
		return mapper.map(document, DocumentDTO.class);

	}

	@Override
	public DocumentDTO update(Long id, DocumentDTO documentDTO) {
		Document existant = documentRepository.findById(id)
					.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOCUMENT, id)));
		if (!documentDTO.getIdDocument().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOCUMENT, id));
		}
		Document document = mapper.map(documentDTO, Document.class);
		// Idem qu'à la création : un appelant qui ne renvoie pas le statut de
		// validation ne doit pas effacer la décision déjà prise sur la pièce.
		if (document.getStatutValidation() == null) {
			document.setStatutValidation(existant.getStatutValidation());
		}
		document = documentRepository.save(document);
		return mapToDTO(document);
	}
	
	/**
	 * @param files
	 * @param metadata
	 * @param uploadDirname
	 * @return
	 * @throws IOException
	 */
	
	
	@Override
	public List<DocumentDTO> saveDocument(Object object, MultipartFile[] files,
										  Map<String, String> metadata,
										  String uploadDirname) throws IOException {
		List<DocumentDTO> responses = new ArrayList<>();
		List<DocumentDTO> validDocuments = new ArrayList<>();
		
		// Liste des extensions autorisées
		Set<String> extensionAutorise = new HashSet<>(Arrays.asList(
				"zip", "rar", "tar", "gz", "bz2", "xz", "7z", "cab", "lz", "z"
		));
		
		for (int i = 0; i < files.length; i++) { // Utilisation de l'index dans la boucle
			MultipartFile file = files[i];
			String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
			String extension = fileExtension.getFileExtension(originalFilename);
			
			// Vérification de l'extension
			if (!extensionAutorise.contains(extension)) {
				throw new FileNotSupportedException(ErrorMessages.getFileNotSupportedMessage(originalFilename, extension));
			}
			
			// Vérification des métadonnées
			if (!metadata.containsKey(originalFilename)) {
				throw new IOException("Missing metadata for file: " + originalFilename);
			}
			
			// Construction du DTO pour le document
			DocumentDTO documentDTO = new DocumentDTO();

			if (object instanceof DemandeAccreditationDTO) {
				DemandeAccreditationDTO demandeAccreditationDTO = mapper.map(object, DemandeAccreditationDTO.class);
				documentDTO.setDemandeAccreditation(demandeAccreditationDTO);
			} else if (object instanceof DossierSuiviDTO) {
				DossierSuiviDTO dossierSuiviDTO = mapper.map(object, DossierSuiviDTO.class);
				documentDTO.setDossierSuivi(dossierSuiviDTO);
			} else {
				NotificationDTO notificationDTO = mapper.map(object, NotificationDTO.class);
				documentDTO.setNotification(notificationDTO);
			}
			
			// Configuration du document DTO
			documentDTO.setNomDocument(originalFilename);
			String type = metadata.get(originalFilename);
			
			try {
				TypeDocument typeDocument = typeDocumentRepository.findTypeDocumentByLibelleTypeDocument(type);
				TypeDocumentDTO typeDocumentDTO = mapper.map(typeDocument, TypeDocumentDTO.class);
				documentDTO.setTypeDocument(typeDocumentDTO);
				//lien à modifier
				documentDTO.setLienDocument(uploadDirname + "\\" + originalFilename);
				
				// Ajout à la liste des documents valides
				validDocuments.add(documentDTO);
			} catch (MappingException e) {
				throw new MappingException("Erreur de type pour le fichier: " + originalFilename, e);
			}
		}
		
		// Enregistrement des documents uniquement si tous les fichiers sont valides
		for (int i = 0; i < validDocuments.size(); i++) { // Utilisation de l'index pour accéder aux fichiers valides
			DocumentDTO document = validDocuments.get(i); // Récupération du document valide
			
			try {
				DocumentDTO createdDocument = self.create(document); // Appel via le proxy pour respecter le @Transactional de create()
				responses.add(createdDocument);
				
				// Sauvegarde du fichier sur le système de fichiers
				Path filePath = Paths.get(uploadDirname, document.getNomDocument());
				Files.createDirectories(filePath.getParent()); // Crée les répertoires parents si nécessaire
				
				try (InputStream inputStream = files[i].getInputStream()) { // Utilisation de l'index correct
					Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
				}
			} catch (IOException e) {
				throw new IOException("Error saving file: " + document.getNomDocument(), e);
			}
		}
		
		return responses;
	}
	
	
	@Override
	public void delete(Long id) {
		Document document = documentRepository.findById(id)
									.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOCUMENT, id)));
		document.setStatut(new Statut(EStatut.INACTIF));
		document.setLastModifiedDate(Instant.now());
		documentRepository.save(document);
	}

	@Override
	public DocumentDTO valider(Long id, String commentaire) {
		Document document = documentRepository.findById(id)
									.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOCUMENT, id)));
		document.setStatutValidation(EStatutValidationDocument.VALIDEE);
		document.setCommentaireValidation(commentaire);
		document.setValidePar(acteurCourant());
		document.setDateValidation(Instant.now());
		document = documentRepository.save(document);
		auditService.tracer("PIECE_VALIDEE", "Document", id, commentaire);
		return mapToDTO(document);
	}

	@Override
	public DocumentDTO rejeter(Long id, String motif) {
		Document document = documentRepository.findById(id)
									.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOCUMENT, id)));
		document.setStatutValidation(EStatutValidationDocument.REJETEE);
		document.setCommentaireValidation(motif);
		document.setValidePar(acteurCourant());
		document.setDateValidation(Instant.now());
		document = documentRepository.save(document);
		auditService.tracer("PIECE_REJETEE", "Document", id, motif);
		return mapToDTO(document);
	}

	/** Login de l'utilisateur courant depuis le contexte de sécurité, "system" par défaut. */
	private String acteurCourant() {
		try {
			String name = SecurityContextHolder.getContext().getAuthentication().getName();
			return (name == null || name.isEmpty()) ? "system" : name;
		} catch (Exception e) {
			return "system";
		}
	}

	private DocumentDTO mapToDTO(Document document) {
		DocumentDTO dto = new DocumentDTO();
		if (document != null) {
			dto = mapper.map(document, DocumentDTO.class);
			String date = dateFormatter.getInstantDateString(dto.getDateDepot());
			dto.setDateDepotString(date);
		}
		return dto;
	}
}
