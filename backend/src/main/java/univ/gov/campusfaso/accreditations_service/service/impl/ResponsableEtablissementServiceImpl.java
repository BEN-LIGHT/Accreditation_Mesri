package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.ResponsableEtablissement;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.EtablissementRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.ResponsableEtablissementRepository;
import univ.gov.campusfaso.accreditations_service.dto.ResponsableEtablissementDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.ResponsableEtablissementService;
import univ.gov.campusfaso.accreditations_service.utils.DateFormatter;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResponsableEtablissementServiceImpl implements ResponsableEtablissementService {
	
	private final ResponsableEtablissementRepository responsableEtablissementRepository;
	private final EtablissementRepository etablissementRepository;
	private final Mapper mapper;
	private final DateFormatter dateFormatter;
	
	@Override
	public List<ResponsableEtablissementDTO> findAll() {
		return responsableEtablissementRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public ResponsableEtablissementDTO findById(Long id) {
		ResponsableEtablissement responsableEtablissement = responsableEtablissementRepository.findById(id)
																	.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Responsable etablissement", id)));
		return mapToDTO(responsableEtablissement);
	}
	
	@Override
	public ResponsableEtablissementDTO create(ResponsableEtablissementDTO responsableEtablissementDTO) {
		if (responsableEtablissementDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (responsableEtablissementDTO.getIdResponsableEtablissement() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		Long idEtablissement = responsableEtablissementDTO.getEtablissement().getIdEtablissement();
		etablissementRepository.findById(idEtablissement).
				orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement", idEtablissement)));
		
		ResponsableEtablissement responsableEtablissement = mapper.map(responsableEtablissementDTO, ResponsableEtablissement.class);
		responsableEtablissement = responsableEtablissementRepository.save(responsableEtablissement);
		return mapToDTO(responsableEtablissement);
		
	}
	
	@Override
	public ResponsableEtablissementDTO update(Long id, ResponsableEtablissementDTO resp) {
		if (!responsableEtablissementRepository.existsById(id) || !resp.getIdResponsableEtablissement().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Responsable etablissement", id));
		}
		ResponsableEtablissement responsableEtablissement = mapper.map(resp, ResponsableEtablissement.class);
		responsableEtablissement = responsableEtablissementRepository.save(responsableEtablissement);
		return mapToDTO(responsableEtablissement);
		
	}
	
	@Override
	public void delete(Long id) {
		ResponsableEtablissement resp = responsableEtablissementRepository.findById(id)
												.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Responsable etablissement", id)));
		resp.setStatut(new Statut(EStatut.INACTIF));
		resp.setLastModifiedDate(Instant.now());
		responsableEtablissementRepository.save(resp);
	}
	
	private ResponsableEtablissementDTO mapToDTO(ResponsableEtablissement responsableEtablissement) {
		ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
		if (responsableEtablissement != null) {
			dto = mapper.map(responsableEtablissement, ResponsableEtablissementDTO.class);
			String date = dateFormatter.getLocalDateString(dto.getDateNomination());
			dto.setDateNominationString(date);
		}
		return dto;
	}
}
