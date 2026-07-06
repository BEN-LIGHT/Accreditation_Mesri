package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeDocument;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeDocumentRepository;
import univ.gov.campusfaso.accreditations_service.dto.TypeDocumentDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeDocumentService;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeDocumentServiceImpl implements TypeDocumentService {
	
	private final TypeDocumentRepository typeDocumentRepository;
	private final Mapper mapper;
	
	@Override
	public List<TypeDocumentDTO> findAll() {
		return typeDocumentRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public TypeDocumentDTO findById(Long id) {
		TypeDocument ty = typeDocumentRepository.findById(id)
								  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type document", id)));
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
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type document", id));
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
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type document", id)));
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
