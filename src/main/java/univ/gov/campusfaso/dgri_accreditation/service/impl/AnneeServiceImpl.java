package univ.gov.campusfaso.dgri_accreditation.service.impl;

import lombok.RequiredArgsConstructor;
import com.github.dozermapper.core.Mapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Annee;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.AnneeRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.AnneeService;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnneeServiceImpl implements AnneeService {

	private static final String ENTITE_ANNEE = "Année ";

	private final AnneeRepository anneeRepository;
	private final Mapper mapper;
	
	@Override
	public List<AnneeDTO> findAll() {
		return anneeRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public AnneeDTO findById(Long id) {
		Annee annee = anneeRepository.findById(id)
							  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_ANNEE, id)));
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
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_ANNEE, id));
		}
		Annee annee = mapper.map(updateAnneeDTO, Annee.class);
		annee = anneeRepository.save(annee);
		return mapToDTO(annee);
	}
	
	@Override
	public void delete(Long id) {
		Annee annee = anneeRepository.findById(id)
							  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_ANNEE, id)));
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
