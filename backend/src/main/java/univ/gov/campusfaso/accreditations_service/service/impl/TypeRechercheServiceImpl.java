package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeRecherche;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeRechercheRepository;
import univ.gov.campusfaso.accreditations_service.dto.TypeRechercheDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeRechercheService;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeRechercheServiceImpl implements TypeRechercheService {
	
	private final TypeRechercheRepository typeRechercheRepository;
	private final Mapper mapper;
	
	@Override
	public List<TypeRechercheDTO> findAll() {
		return typeRechercheRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public TypeRechercheDTO findById(Long id) {
		TypeRecherche ty = typeRechercheRepository.findById(id)
								   .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type recherche", id)));
		return mapToDTO(ty);
	}
	
	@Override
	public TypeRechercheDTO create(TypeRechercheDTO typeRechercheDTO) {
		if (typeRechercheDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (typeRechercheDTO.getIdTypeRecherche() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		TypeRecherche typeRecherche = mapper.map(typeRechercheDTO, TypeRecherche.class);
		return mapToDTO(typeRechercheRepository.save(typeRecherche));
	}
	
	@Override
	public TypeRechercheDTO update(Long id, TypeRechercheDTO typeRechercheDTO) {
		if (!typeRechercheRepository.existsById(id) || !typeRechercheDTO.getIdTypeRecherche().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type recherche", id));
		}
		TypeRecherche typeRecherche = mapper.map(typeRechercheDTO, TypeRecherche.class);
		typeRecherche = typeRechercheRepository.save(typeRecherche);
		return mapToDTO(typeRecherche);
	}
	
	@Override
	public void delete(Long id) {
		TypeRecherche typeRecherche = typeRechercheRepository.findById(id)
											  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type recherche", id)));
		typeRecherche.setStatut(new Statut(EStatut.INACTIF));
		typeRecherche.setLastModifiedDate(Instant.now());
		typeRechercheRepository.save(typeRecherche);
	}
	
	private TypeRechercheDTO mapToDTO(TypeRecherche typeRecherche) {
		TypeRechercheDTO dto = new TypeRechercheDTO();
		if (typeRecherche != null) {
			dto = mapper.map(typeRecherche, TypeRechercheDTO.class);
		}
		return dto;
	}
}
