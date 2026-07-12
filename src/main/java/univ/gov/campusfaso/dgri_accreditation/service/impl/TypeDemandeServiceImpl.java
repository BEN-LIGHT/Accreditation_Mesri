package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeDemandeService;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeDemandeServiceImpl implements TypeDemandeService {
	private final TypeDemandeRepository typeDemandeRepository;
	private final Mapper mapper;
	
	@Override
	public List<TypeDemandeDTO> findAll() {
		return typeDemandeRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public TypeDemandeDTO findById(Long id) {
		TypeDemande typeDemande = typeDemandeRepository.findById(id)
										  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type demande", id)));
		return mapToDTO(typeDemande);
	}
	
	@Override
	public TypeDemandeDTO create(TypeDemandeDTO createTypeDemandeDTO) {
		if (createTypeDemandeDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (createTypeDemandeDTO.getIdTypeDemande() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		TypeDemande typeDemande = mapper.map(createTypeDemandeDTO, TypeDemande.class);
		typeDemande = typeDemandeRepository.save(typeDemande);
		return mapToDTO(typeDemande);
	}
	
	@Override
	public TypeDemandeDTO update(Long id, TypeDemandeDTO updateTypeDemandeDTO) {
		if (!typeDemandeRepository.existsById(id) || !updateTypeDemandeDTO.getIdTypeDemande().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type demande", id));
		}
		TypeDemande typeDemande = mapper.map(updateTypeDemandeDTO, TypeDemande.class);
		typeDemande = typeDemandeRepository.save(typeDemande);
		return mapToDTO(typeDemande);
	}
	
	@Override
	public void delete(Long id) {
		TypeDemande typeDemande = typeDemandeRepository.findById(id)
										  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type demande", id)));
		typeDemande.setStatut(new Statut(EStatut.INACTIF));
		typeDemande.setLastModifiedDate(Instant.now());
		typeDemandeRepository.save(typeDemande);
	}
	
	private TypeDemandeDTO mapToDTO(TypeDemande typeDemande) {
		TypeDemandeDTO dto = new TypeDemandeDTO();
		if (typeDemande != null) {
			dto = mapper.map(typeDemande, TypeDemandeDTO.class);
		}
		return dto;
	}
}
