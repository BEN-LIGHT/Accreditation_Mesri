package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDocument;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDocumentRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeDocumentService;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeDocumentServiceImpl implements TypeDocumentService {

	private static final String ENTITE_TYPE_DOCUMENT = "type document";

	private final TypeDocumentRepository typeDocumentRepository;
	private final Mapper mapper;
	
	@Override
	public List<TypeDocumentDTO> findAll() {
		return typeDocumentRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public TypeDocumentDTO findById(Long id) {
		TypeDocument ty = typeDocumentRepository.findById(id)
								  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_DOCUMENT, id)));
		return mapToDTO(ty);
	}
	
	@Override
	public TypeDocumentDTO create(TypeDocumentDTO typeDocumentDTO) {
		if (typeDocumentDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (typeDocumentDTO.getIdTypeDocument() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		TypeDocument typeDocument = mapper.map(typeDocumentDTO, TypeDocument.class);
		typeDocument = typeDocumentRepository.save(typeDocument);
		return mapToDTO(typeDocument);
	}
	
	@Override
	public TypeDocumentDTO update(Long id, TypeDocumentDTO updateTypeDocumentDTO) {
		if (!typeDocumentRepository.existsById(id) || !updateTypeDocumentDTO.getIdTypeDocument().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_DOCUMENT, id));
		}
		TypeDocument typeDocument = mapper.map(updateTypeDocumentDTO, TypeDocument.class);
		typeDocument = typeDocumentRepository.save(typeDocument);
		return mapToDTO(typeDocument);
	}
	
	/**
	 * @return
	 */
	@Override
	public TypeDocumentDTO findByLibelle(String libelle) {
		TypeDocument typeDocument = typeDocumentRepository.findTypeDocumentByLibelleTypeDocument(libelle);
		return mapToDTO(typeDocument);
	}
	
	@Override
	public void delete(Long id) {
		TypeDocument typeDocument = typeDocumentRepository.findById(id)
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_DOCUMENT, id)));
		typeDocument.setStatut(new Statut(EStatut.INACTIF));
		typeDocument.setLastModifiedDate(Instant.now());
		typeDocumentRepository.save(typeDocument);
		
	}
	
	private TypeDocumentDTO mapToDTO(TypeDocument typeDocument) {
		TypeDocumentDTO dto = new TypeDocumentDTO();
		if (typeDocument != null) {
			dto = mapper.map(typeDocument, TypeDocumentDTO.class);
		}
		return dto;
	}
}
