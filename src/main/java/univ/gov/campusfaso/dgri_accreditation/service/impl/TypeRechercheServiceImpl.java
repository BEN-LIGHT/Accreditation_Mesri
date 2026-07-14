package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeRecherche;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeRechercheRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeRechercheDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeRechercheService;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeRechercheServiceImpl implements TypeRechercheService {

	private static final String ENTITE_TYPE_RECHERCHE = "type recherche";

	private final TypeRechercheRepository typeRechercheRepository;
	private final Mapper mapper;
	
	@Override
	public List<TypeRechercheDTO> findAll() {
		return typeRechercheRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public TypeRechercheDTO findById(Long id) {
		TypeRecherche ty = typeRechercheRepository.findById(id)
								   .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_RECHERCHE, id)));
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
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_RECHERCHE, id));
		}
		TypeRecherche typeRecherche = mapper.map(typeRechercheDTO, TypeRecherche.class);
		typeRecherche = typeRechercheRepository.save(typeRecherche);
		return mapToDTO(typeRecherche);
	}
	
	@Override
	public void delete(Long id) {
		TypeRecherche typeRecherche = typeRechercheRepository.findById(id)
											  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_RECHERCHE, id)));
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
