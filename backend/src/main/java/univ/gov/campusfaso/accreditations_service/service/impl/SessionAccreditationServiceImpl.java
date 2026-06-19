package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.SessionAccreditation;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.AnneeRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.SessionAccreditationRepository;
import univ.gov.campusfaso.accreditations_service.dto.SessionAccreditationDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.SessionAccreditationService;
import univ.gov.campusfaso.accreditations_service.utils.DateFormatter;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionAccreditationServiceImpl implements SessionAccreditationService {
	private final SessionAccreditationRepository sessionAccreditationRepository;
	private final AnneeRepository anneeRepository;
	private final Mapper mapper;
	private final DateFormatter dateFormatter;
	
	@Override
	public List<SessionAccreditationDTO> findAll() {
		return sessionAccreditationRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public SessionAccreditationDTO findById(Long id) {
		SessionAccreditation sessionAccreditation = sessionAccreditationRepository.findById(id)
															.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Session", id)));
		return mapToDTO(sessionAccreditation);
	}
	
	@Override
	public SessionAccreditationDTO create(SessionAccreditationDTO createSessionDTO) {
		if (createSessionDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		
		if (createSessionDTO.getIdSession() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		Long idAnnee = createSessionDTO.getAnnee().getIdAnnee();
		
		anneeRepository.findById(idAnnee)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Année", idAnnee)));
		SessionAccreditation sessionAccreditation = mapper.map(createSessionDTO, SessionAccreditation.class);
		sessionAccreditation = sessionAccreditationRepository.save(sessionAccreditation);
		
		return mapToDTO(sessionAccreditation);
	}
	
	@Override
	public SessionAccreditationDTO update(Long id, SessionAccreditationDTO updateSessionDTO) {
		
		if (!sessionAccreditationRepository.existsById(id) || updateSessionDTO.getIdSession() != id) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Session", id));
		}
		Long idAnnee = updateSessionDTO.getAnnee().getIdAnnee();
		anneeRepository.findById(idAnnee)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Année", id)));
		
		SessionAccreditation sessionAccreditation = mapper.map(updateSessionDTO, SessionAccreditation.class);
		sessionAccreditation = sessionAccreditationRepository.save(sessionAccreditation);
		return mapToDTO(sessionAccreditation);
	}
	
	@Override
	public void delete(Long id) {
		SessionAccreditation sessionAccreditation = sessionAccreditationRepository.findById(id)
															.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Session", id)));
		sessionAccreditation.setStatut(new Statut(EStatut.INACTIF));
		sessionAccreditation.setLastModifiedDate(Instant.now());
		sessionAccreditationRepository.save(sessionAccreditation);
	}
	
	public SessionAccreditationDTO getLatestSession() {
		SessionAccreditation sessionAccreditation = sessionAccreditationRepository.findLatestSession("ACTIF");
		return mapToDTO(sessionAccreditation);
	}
	
	private SessionAccreditationDTO mapToDTO(SessionAccreditation sessionAccreditation) {
		SessionAccreditationDTO dto = new SessionAccreditationDTO();
		if (sessionAccreditation != null) {
			dto = mapper.map(sessionAccreditation, SessionAccreditationDTO.class);
			String dateFerme = dateFormatter.getLocalDateString(dto.getDateFermeture());
			String dateOuvert = dateFormatter.getLocalDateString(dto.getDateOuverture());
			dto.setDateFermetureString(dateFerme);
			dto.setDateOuvertureString(dateOuvert);
		}
		return dto;
	}
}
