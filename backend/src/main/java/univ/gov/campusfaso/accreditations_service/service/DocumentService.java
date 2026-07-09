package univ.gov.campusfaso.accreditations_service.service;

import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.accreditations_service.dto.DocumentDTO;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface DocumentService {
	List<DocumentDTO> findAll();

	/** Pièces d'une demande donnée (filtrage en base, pas en mémoire). */
	List<DocumentDTO> findByDemande(Long idDemande);

	DocumentDTO findById(Long id);
	
	DocumentDTO create(DocumentDTO documentDTO);
	
	DocumentDTO update(Long id, DocumentDTO documentDTO);
	
	List<DocumentDTO> saveDocument(Object object, MultipartFile[] files, Map<String, String> metadata, String uplaodDirname) throws IOException;

	void delete(Long id);

	/** Valide une pièce justificative (agent/admin). */
	DocumentDTO valider(Long id, String commentaire);

	/** Rejette une pièce justificative avec motif obligatoire (agent/admin). */
	DocumentDTO rejeter(Long id, String motif);
}
