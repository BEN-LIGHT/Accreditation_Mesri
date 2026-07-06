package univ.gov.campusfaso.accreditations_service.service.impl;

import lombok.RequiredArgsConstructor;
import com.github.dozermapper.core.Mapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Annee;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.AnneeRepository;
import univ.gov.campusfaso.accreditations_service.dto.AnneeDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.AnneeService;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnneeServiceImpl implements AnneeService {
	
	private final AnneeRepository anneeRepository;
	private final Mapper mapper;
	
	@Override
	public List<AnneeDTO> findAll() {
		return anneeRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public AnneeDTO findById(Long id) {
		Annee annee = anneeRepository.findById(id)
							  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Année ", id)));
		return mapToDTO(annee);
	}
	
	@Override
	public AnneeDTO create(AnneeDTO createAnneeDTO) {
		if (createAnneeDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (createAnneeDTO.getIdAnnee() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		Annee annee = mapper.map(createAnneeDTO, Annee.class);
		return mapToDTO(anneeRepository.save(annee));
	}
	
	@Override
	public AnneeDTO update(Long id, AnneeDTO updateAnneeDTO) {
		if (!anneeRepository.existsById(id) || !updateAnneeDTO.getIdAnnee().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Année ", id));
		}
		Annee annee = mapper.map(updateAnneeDTO, Annee.class);
		annee = anneeRepository.save(annee);
		return mapToDTO(annee);
	}
	
	@Override
	public void delete(Long id) {
		Annee annee = anneeRepository.findById(id)
							  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Année ", id)));
		annee.setStatut(new Statut(EStatut.INACTIF));
		annee.setLastModifiedDate(Instant.now());
		anneeRepository.save(annee);
	}
	
	private AnneeDTO mapToDTO(Annee annee) {
		AnneeDTO dto = new AnneeDTO();
		if (annee != null) {
			dto = mapper.map(annee, AnneeDTO.class);
		} else {
			log.warn("L'entité Annee est null. Un DTO vide sera retourné.");
		}
		return dto;
	}
}
