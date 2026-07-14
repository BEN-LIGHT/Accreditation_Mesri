package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEtablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeEtablissementService;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeEtablissementServiceImpl implements TypeEtablissementService {

	private static final String ENTITE_TYPE_ETABLISSEMENT = "type etablissement";

	private final TypeEtablissementRepository typeEtablissementRepository;
	private final Mapper mapper;
	
	@Override
	public List<TypeEtablissementDTO> findAll() {
		return typeEtablissementRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public TypeEtablissementDTO findById(Long id) {
		TypeEtablissement ty = typeEtablissementRepository.findById(id)
									   .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_ETABLISSEMENT, id)));
		return mapToDTO(ty);
	}
	
	@Override
	public TypeEtablissementDTO create(TypeEtablissementDTO typeEtablissementDTO) {
		if (typeEtablissementDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (typeEtablissementDTO.getIdTypeEtablissement() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		TypeEtablissement typeEtablissement = mapper.map(typeEtablissementDTO, TypeEtablissement.class);
		return mapToDTO(typeEtablissementRepository.save(typeEtablissement));
	}
	
	@Override
	public TypeEtablissementDTO update(Long id, TypeEtablissementDTO typeEtablissementDTO) {
		if (!typeEtablissementRepository.existsById(id) || !typeEtablissementDTO.getIdTypeEtablissement().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_ETABLISSEMENT, id));
		}
		TypeEtablissement typeEtablissement = mapper.map(typeEtablissementDTO, TypeEtablissement.class);
		typeEtablissement = typeEtablissementRepository.save(typeEtablissement);
		
		return mapToDTO(typeEtablissement);
	}
	
	@Override
	public void delete(Long id) {
		TypeEtablissement typeEtablissement = typeEtablissementRepository.findById(id)
													  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_ETABLISSEMENT, id)));
		typeEtablissement.setStatut(new Statut(EStatut.INACTIF));
		typeEtablissement.setLastModifiedDate(Instant.now());
		typeEtablissementRepository.save(typeEtablissement);
	}
	
	private TypeEtablissementDTO mapToDTO(TypeEtablissement typeEtablissement) {
		TypeEtablissementDTO dto = new TypeEtablissementDTO();
		if (typeEtablissement != null) {
			dto = mapper.map(typeEtablissement, TypeEtablissementDTO.class);
		}
		return dto;
	}
}
